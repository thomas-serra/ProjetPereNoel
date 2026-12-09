package src.village;

import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A geographical zone identified by a name and containing {@link Place}s.
 * All werewolf {@link Pack}s located across the places of a zone belong to the same {@link Colony}.
 */
public class Zone {
    private String name;
    private final List<Place> places = new ArrayList<>();

    public Zone(String name) {
        setName(name);
    }

    public Zone(String name, List<Place> initialPlaces) {
        this(name);
        if (initialPlaces == null) {
            throw new IllegalArgumentException("Initial places list cannot be null");
        }
        for (Place place : initialPlaces) {
            addPlace(place);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Zone name cannot be null or blank");
        }
        this.name = name;
    }

    public List<Place> getPlaces() {
        return Collections.unmodifiableList(places);
    }

    public int getNbPlaces() {
        return places.size();
    }

    public boolean containsPlace(Place place) {
        return places.contains(place);
    }

    /**
     * Returns all werewolf {@link Pack}s currently occupying places in this zone.
     */
    public List<Pack> getPacks() {
        List<Pack> zonePacks = new ArrayList<>();
        for (Place place : places) {
            if (place.getPack() != null) {
                zonePacks.add(place.getPack());
            }
        }
        return Collections.unmodifiableList(zonePacks);
    }

    /**
     * Returns the {@link Colony} to which the packs in this zone belong,
     * or {@code null} if no colonized pack is present in this zone.
     */
    public Colony getColony() {
        for (Place place : places) {
            Pack placePack = place.getPack();
            if (placePack != null && placePack.getColony() != null) {
                return placePack.getColony();
            }
        }
        return null;
    }

    public void addPlace(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("Place cannot be null");
        }
        if (places.contains(place)) {
            throw new IllegalArgumentException("This place is already in this zone");
        }
        if (place.getZone() != null) {
            throw new IllegalArgumentException("This place already belongs to another zone");
        }

        Pack incomingPack = place.getPack();
        Colony existingZoneColony = getColony();
        if (incomingPack != null && existingZoneColony != null
                && incomingPack.getColony() != null && incomingPack.getColony() != existingZoneColony) {
            throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
        }

        places.add(place);
        place.setZone(this);

        if (incomingPack != null) {
            if (existingZoneColony != null && incomingPack.getColony() == null) {
                existingZoneColony.addPack(incomingPack);
            } else if (existingZoneColony == null && incomingPack.getColony() != null) {
                for (Pack otherPack : getPacks()) {
                    if (otherPack.getColony() == null) {
                        incomingPack.getColony().addPack(otherPack);
                    }
                }
            }
        }
    }

    public void removePlace(Place place) {
        if (place == null || !places.contains(place)) {
            throw new IllegalArgumentException("This place is not in this zone");
        }
        places.remove(place);
        if (place.getZone() == this) {
            place.setZone(null);
        }
    }

    /**
     * Announces an event across every {@link Place} (and its buildings) in this zone.
     *
     * @param event the event to announce
     */
    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        for (Place place : new ArrayList<>(places)) {
            place.announceEvent(event);
        }
    }

    @Override
    public String toString() {
        return "Zone{" +
                "name='" + name + '\'' +
                ", nbPlaces=" + places.size() +
                '}';
    }
}
