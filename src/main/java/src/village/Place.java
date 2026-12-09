package src.village;

import src.buildings.Building;
import src.events.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A place ("lieu") inside a {@link Zone}, identified by a name and able to hold
 * up to a fixed capacity of {@link Building}s.
 */
public class Place {
    private String name;
    private final int buildingCapacity;
    private final List<Building> buildings = new ArrayList<>();
    private Zone zone;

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
                '}';
    }
}
