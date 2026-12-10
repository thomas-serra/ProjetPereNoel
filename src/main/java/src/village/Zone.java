package src.village;

import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;
import src.events.FuneralMeeting;
import src.buildings.Building;
import src.buildings.Reserve;
import src.characters.Character;
import src.modules.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.io.PrintStream;
import java.util.Scanner;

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

    /**
     * Runs one complete time interval of the village simulation.
     * Random changes are deliberately best-effort: a random reserve or
     * character can remain unchanged when no suitable target exists.
     */
    public void advanceTime() {
        advanceTime(new Random());
    }

    public void advanceTime(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random generator cannot be null");
        }

        List<Building> buildings = getAllBuildings();
        List<Character> characters = getAllCharacters();

        if (!characters.isEmpty()) {
            int modifiedCharacters = 1 + random.nextInt(Math.min(3, characters.size()));
            for (int i = 0; i < modifiedCharacters; i++) {
                Character character = characters.get(random.nextInt(characters.size()));
                switch (random.nextInt(3)) {
                    case 0 -> character.decreaseHungerLevel(5 + random.nextInt(16));
                    case 1 -> character.decreaseTiredLevel(5 + random.nextInt(16));
                    default -> character.decreaseMagic();
                }
                if (random.nextDouble() < 0.25) {
                    System.out.println(character.sound());
                }
            }
        }

        if (!buildings.isEmpty()) {
            int modifiedBuildings = 1 + random.nextInt(Math.min(3, buildings.size()));
            for (int i = 0; i < modifiedBuildings; i++) {
                Building building = buildings.get(random.nextInt(buildings.size()));
                if (!(building instanceof Reserve)) {
                    double degradation = 5 + random.nextInt(16);
                    building.setCleanlinessDegree(Math.max(0.0,
                            building.getCleanlinessDegree() - degradation));
                }
            }
        }

        for (Building building : buildings) {
            if (building instanceof Reserve reserve) {
                if (reserve.getInventory().isEmpty() && random.nextDouble() < 0.5) {
                    continue;
                }
                if (!reserve.getInventory().isEmpty() && random.nextDouble() < 0.5) {
                    Food food = reserve.getInventory().keySet()
                            .stream()
                            .skip(random.nextInt(reserve.getInventory().size()))
                            .findFirst()
                            .orElse(null);
                    if (food != null) {
                        try {
                            reserve.addFood(food, 1 + random.nextInt(10));
                        } catch (IllegalArgumentException ignored) {
                            // Capacity can be reached naturally; leave the reserve unchanged.
                        }
                    }
                }
            }
        }

        if (!characters.isEmpty() && random.nextDouble() < 0.20) {
            Character deceased = characters.get(random.nextInt(characters.size()));
            announceEvent(new FuneralMeeting(deceased));
        }
    }

    /**
     * Convenience aliases for applications that call the principal village loop
     * with a different name.
     */
    public void runMainLoop() {
        runMainLoop(new Scanner(System.in), System.out, 5);
    }

    public void runMainLoop(Scanner scanner, PrintStream out, int maximumSantaActions) {
        if (scanner == null || out == null) {
            throw new IllegalArgumentException("Scanner and output stream cannot be null");
        }
        advanceTime();
        SantaClaus.getInstance().openMenu(getAllBuildings(), scanner, out, maximumSantaActions);
    }

    public void runMainLoop(Random random, Scanner scanner, PrintStream out, int maximumSantaActions) {
        if (scanner == null || out == null) {
            throw new IllegalArgumentException("Scanner and output stream cannot be null");
        }
        advanceTime(random);
        SantaClaus.getInstance().openMenu(getAllBuildings(), scanner, out, maximumSantaActions);
    }

    public void run() {
        runMainLoop();
    }

    public void simulateTimeStep() {
        advanceTime();
    }

    public List<Building> getAllBuildings() {
        List<Building> buildings = new ArrayList<>();
        for (Place place : places) {
            buildings.addAll(place.getBuildings());
        }
        return Collections.unmodifiableList(buildings);
    }

    public List<Character> getAllCharacters() {
        List<Character> characters = new ArrayList<>();
        for (Place place : places) {
            characters.addAll(place.getVillageCharacters());
        }
        return Collections.unmodifiableList(characters);
    }

    @Override
    public String toString() {
        return "Zone{" +
                "name='" + name + '\'' +
                ", nbPlaces=" + places.size() +
                '}';
    }
}
