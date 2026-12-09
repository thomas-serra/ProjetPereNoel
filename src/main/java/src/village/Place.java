package src.village;

import src.buildings.Building;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A place ("lieu") inside a {@link Zone}, identified by a name, able to hold
 * up to a fixed capacity of {@link Building}s, and at most one werewolf {@link Pack}.
 */
public class Place {
    private String name;
    private final int buildingCapacity;
    private final List<Building> buildings = new ArrayList<>();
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
