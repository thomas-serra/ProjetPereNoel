package src.village;

import src.buildings.Building;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A place ("lieu") inside a {@link Zone}, identified by a name, able to hold
 * up to a fixed capacity of {@link Building}s, at most one werewolf {@link Pack},
 * and wandering solitary {@link Werewolf}s.
 */
public class Place {
    private String name;
    private final int buildingCapacity;
    private final List<Building> buildings = new ArrayList<>();
    private final List<Werewolf> solitaryWerewolves = new ArrayList<>();
    private Zone zone;
    private Pack pack;

    public Place(String name, int buildingCapacity) {
        setName(name);
        if (buildingCapacity < 0) {
            throw new IllegalArgumentException("Building capacity cannot be negative");
        }
        this.buildingCapacity = buildingCapacity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Place name cannot be null or blank");
        }
        this.name = name;
    }

    public int getBuildingCapacity() {
        return buildingCapacity;
    }

    public int getNbBuildings() {
        return buildings.size();
    }

    public boolean isFull() {
        return buildings.size() >= buildingCapacity;
    }

    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    public boolean containsBuilding(Building building) {
        return buildings.contains(building);
    }

    public void addBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        if (buildings.contains(building)) {
            throw new IllegalArgumentException("This building is already in this place");
        }
        if (building.getPlace() != null) {
            throw new IllegalArgumentException("This building already belongs to another place");
        }
        if (buildings.size() >= buildingCapacity) {
            throw new IllegalArgumentException("The place's building capacity has already been reached");
        }
        buildings.add(building);
        building.setPlace(this);
    }

    public void removeBuilding(Building building) {
        if (building == null || !buildings.contains(building)) {
            throw new IllegalArgumentException("This building is not in this place");
        }
        buildings.remove(building);
        if (building.getPlace() == this) {
            building.setPlace(null);
        }
    }

    public Pack getPack() {
        return pack;
    }

    public boolean hasPack() {
        return pack != null;
    }

    /**
     * Places a werewolf {@link Pack} in this place.
     * A place can contain at most one pack, a pack can only be in one place at a time,
     * and all packs in the same {@link Zone} must belong to the same {@link Colony}.
     *
     * @param pack the pack to place here
     */
    public void addPack(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("Pack cannot be null");
        }
        if (this.pack != null) {
            throw new IllegalArgumentException("There is already a pack in this place");
        }
        if (pack.getPlace() != null) {
            throw new IllegalArgumentException("This pack is already in another place");
        }
        Colony existingZoneColony = zone != null ? zone.getColony() : null;
        if (existingZoneColony != null && pack.getColony() != null && pack.getColony() != existingZoneColony) {
            throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
        }

        this.pack = pack;
        pack.setPlace(this);

        if (zone != null) {
            if (existingZoneColony != null && pack.getColony() == null) {
                existingZoneColony.addPack(pack);
            } else if (existingZoneColony == null && pack.getColony() != null) {
                for (Pack otherPack : zone.getPacks()) {
                    if (otherPack.getColony() == null) {
                        pack.getColony().addPack(otherPack);
                    }
                }
            }
        }
    }

    public void removePack() {
        if (this.pack == null) {
            throw new IllegalStateException("There is no pack in this place");
        }
        Pack removed = this.pack;
        this.pack = null;
        if (removed.getPlace() == this) {
            removed.leavePlace();
        }
    }

    public List<Werewolf> getSolitaryWerewolves() {
        return Collections.unmodifiableList(solitaryWerewolves);
    }

    /**
     * Registers a solitary werewolf at this place.
     * If there is no pack at this place and a solitary werewolf of the opposite sex is already here,
     * they meet, form a new {@link Pack}, and are no longer solitary.
     *
     * @param werewolf the solitary werewolf arriving at this place
     * @return the newly formed {@link Pack} if an encounter formed one, or {@code null} otherwise
     */
    public Pack addSolitaryWerewolf(Werewolf werewolf) {
        if (werewolf == null) {
            throw new IllegalArgumentException("Werewolf cannot be null");
        }
        if (!werewolf.isSolitary()) {
            throw new IllegalArgumentException("Only a solitary werewolf can roam independently in a place");
        }
        if (werewolf.getCurrentPlace() != null && werewolf.getCurrentPlace() != this) {
            werewolf.getCurrentPlace().removeSolitaryWerewolf(werewolf);
        }
        if (!solitaryWerewolves.contains(werewolf)) {
            solitaryWerewolves.add(werewolf);
        }
        werewolf.assignCurrentPlace(this);

        if (!hasPack()
                && werewolf.isAlive()
                && werewolf.getTransformationState() != Werewolf.TransformationState.DEFINITIVE_HUMAN) {
            for (Werewolf candidate : new ArrayList<>(solitaryWerewolves)) {
                if (candidate != werewolf
                        && candidate.isSolitary()
                        && candidate.isAlive()
                        && candidate.getTransformationState() != Werewolf.TransformationState.DEFINITIVE_HUMAN
                        && candidate.getSex() != werewolf.getSex()) {
                    return formPackFromSolitaryPair(werewolf, candidate);
                }
            }
        }
        return null;
    }

    public void removeSolitaryWerewolf(Werewolf werewolf) {
        if (werewolf == null) {
            return;
        }
        solitaryWerewolves.remove(werewolf);
        if (werewolf.getCurrentPlace() == this) {
            werewolf.assignCurrentPlace(null);
        }
    }

    public Pack formPackFromSolitaryPair(Werewolf w1, Werewolf w2) {
        if (w1 == null || w2 == null || w1 == w2) {
            throw new IllegalArgumentException("Two distinct solitary werewolves are required");
        }
        if (!w1.isSolitary() || !w2.isSolitary()) {
            throw new IllegalStateException("Both werewolves must be solitary to form a new pack");
        }
        if (w1.getSex() == w2.getSex()) {
            throw new IllegalArgumentException("A new pack can only be formed between a solitary male and a solitary female");
        }
        if (hasPack()) {
            throw new IllegalStateException("Cannot form a new pack in a place that already has a pack");
        }

        Werewolf male = w1.getSex() == Sex.MALE ? w1 : w2;
        Werewolf female = w1.getSex() == Sex.FEMALE ? w1 : w2;

        male.prepareToJoinPack();
        female.prepareToJoinPack();

        male.setDominationRank(HierarchyRank.ALPHA);
        female.setDominationRank(HierarchyRank.ALPHA);

        Pack newPack = new Pack("Pack of " + male.getName() + " and " + female.getName(),
                new Pack.AlphaCouple(male, female));
        addPack(newPack);
        return newPack;
    }

    /**
     * Announces an event to all buildings contained in this place.
     *
     * @param event the event to announce
     */
    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        for (Building building : new ArrayList<>(buildings)) {
            building.announceEvent(event);
        }
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    @Override
    public String toString() {
        return "Place{" +
                "name='" + name + '\'' +
                ", buildingCapacity=" + buildingCapacity +
                ", nbBuildings=" + buildings.size() +
                ", pack=" + (pack == null ? "none" : pack.getPackName()) +
                '}';
    }
}
