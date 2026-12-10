package src.village;

import src.buildings.Building;
import src.characters.Character;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class SantaClaus {

    private static final SantaClaus INSTANCE = new SantaClaus();

    private SantaClaus() {
    }

    public static SantaClaus getInstance() {
        return INSTANCE;
    }

    public void inspectBuilding(Building building) {
        inspectBuilding(building, System.out);
    }

    public void inspectBuilding(Building building, PrintStream out) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        out.println(building.getCharacteristics());
        StringBuilder characters = building.getCharacteristicsCharacters();
        if (characters.isEmpty()) {
            out.println("  No characters inside.");
        } else {
            out.print(characters);
        }
    }

    public void requestMaintenance(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.maintainBuilding();
    }

    public void requestRepair(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.repairBuilding();
    }

    public void transferCharacter(Character character, Building origin, Building destination) {
        if (origin == destination || !origin.getLstCharacters().contains(character)) {
            throw new IllegalArgumentException("This character cannot be transferred");
        }
        destination.welcomeCharacter(character);
        if (origin.getLstCharacters().contains(character)) {
            origin.removeCharacter(character);
        }
    }

    /**
     * Compares two buildings by:
     * 1. Alphabetical order of name (case-insensitive, then exact case),
     * 2. Cleanliness degree ascending (dirtiest first),
     * 3. Durability ascending (weakest first).
     */
    public static int compareBuildings(Building first, Building second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Buildings to compare cannot be null");
        }
        int nameComparison = first.getName().compareToIgnoreCase(second.getName());
        if (nameComparison != 0) {
            return nameComparison;
        }
        int exactNameComparison = first.getName().compareTo(second.getName());
        if (exactNameComparison != 0) {
            return exactNameComparison;
        }
        int cleanlinessComparison = Double.compare(first.getCleanlinessDegree(), second.getCleanlinessDegree());
        if (cleanlinessComparison != 0) {
            return cleanlinessComparison;
        }
        return Double.compare(first.getDurability(), second.getDurability());
    }

    /**
     * Sorts the given mutable list of buildings in place using Quicksort.
     */
    public void quickSortBuildings(List<Building> buildings) {
        validateBuildingList(buildings);
        if (buildings.size() <= 1) {
            return;
        }
        quickSort(buildings, 0, buildings.size() - 1);
    }

    /**
     * Returns a new list containing the buildings sorted by Quicksort
     * (alphabetical name, then cleanliness ascending, then durability ascending).
     */
    public List<Building> getSortedBuildings(List<Building> buildings) {
        validateBuildingList(buildings);
        List<Building> sorted = new ArrayList<>(buildings);
        quickSortBuildings(sorted);
        return sorted;
    }

    public List<Building> getSortedBuildings(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("Place cannot be null");
        }
        return getSortedBuildings(place.getBuildings());
    }

    public List<Building> getSortedBuildings(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone cannot be null");
        }
        List<Building> allBuildings = new ArrayList<>();
        for (Place place : zone.getPlaces()) {
            allBuildings.addAll(place.getBuildings());
        }
        return getSortedBuildings(allBuildings);
    }

    public String formatSortedBuildingsCharacteristics(List<Building> buildings) {
        List<Building> sorted = getSortedBuildings(buildings);
        if (sorted.isEmpty()) {
            return "No buildings to display." + System.lineSeparator();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== Buildings (sorted by name, cleanliness, durability) ===").append(System.lineSeparator());
        for (int i = 0; i < sorted.size(); i++) {
            sb.append(i + 1).append(". ").append(sorted.get(i).getCharacteristics()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    public void displaySortedBuildingsCharacteristics(List<Building> buildings) {
        displaySortedBuildingsCharacteristics(buildings, System.out);
    }

    public void displaySortedBuildingsCharacteristics(List<Building> buildings, PrintStream out) {
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        out.print(formatSortedBuildingsCharacteristics(buildings));
    }

    public void openMenu(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone cannot be null");
        }
        List<Building> allBuildings = new ArrayList<>();
        for (Place place : zone.getPlaces()) {
            allBuildings.addAll(place.getBuildings());
        }
        openMenu(allBuildings);
    }

    public void openMenu(List<Building> buildings) {
        openMenu(buildings, new Scanner(System.in), System.out);
    }

    public void openMenu(List<Building> buildings, int maximumActions) {
        openMenu(buildings, new Scanner(System.in), System.out, maximumActions);
    }

    public void openMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        openMenu(buildings, scanner, out, Integer.MAX_VALUE);
    }

    public void openMenu(List<Building> buildings, Scanner scanner, PrintStream out, int maximumActions) {
        validateBuildingList(buildings);
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        if (maximumActions < 0) {
            throw new IllegalArgumentException("Maximum actions cannot be negative");
        }

        boolean running = true;
        int actions = 0;
        while (running) {
            if (actions >= maximumActions) {
                out.println("Action limit reached for this time interval.");
                break;
            }
            out.println();
            out.println("=== Santa Claus Menu ===");
            out.println("1. Display building characteristics (sorted by name, cleanliness, durability)");
            out.println("2. Inspect a building");
            out.println("3. Maintain a building (cleanliness)");
            out.println("4. Repair a building (durability)");
            out.println("5. Transfer a character");
            out.println("0. Exit");
            out.print("Choice: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> displaySortedBuildingsCharacteristics(buildings, out);
                case "2" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        inspectBuilding(selected, out);
                        actions++;
                    }
                }
                case "3" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        try {
                            requestMaintenance(selected);
                            out.println("Building maintained: " + selected.getCharacteristics());
                        } catch (IllegalArgumentException e) {
                            out.println(e.getMessage());
                        }
                    }
                    actions++;
                }
                case "4" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        try {
                            requestRepair(selected);
                            out.println("Building repaired: " + selected.getCharacteristics());
                        } catch (IllegalArgumentException e) {
                            out.println(e.getMessage());
                        }
                    }
                    actions++;
                }
                case "5" -> {
                    transferCharacterFromMenu(buildings, scanner, out);
                    actions++;
                }
                case "0" -> {
                    out.println("Exiting Santa Claus menu.");
                    running = false;
                }
                default -> out.println("Invalid choice. Please enter a number between 0 and 5.");
            }
        }
    }

    private void transferCharacterFromMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        Building origin = selectBuildingFromMenu(buildings, scanner, out);
        if (origin == null) {
            return;
        }
        Character character = selectCharacterFromMenu(origin, scanner, out);
        if (character == null) {
            return;
        }
        Building destination = selectBuildingFromMenu(buildings, scanner, out);
        if (destination == null) {
            return;
        }
        try {
            transferCharacter(character, origin, destination);
            out.println(character.getName() + " has been transferred.");
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private Character selectCharacterFromMenu(Building building, Scanner scanner, PrintStream out) {
        List<Character> characters = building.getLstCharacters();
        if (characters.isEmpty()) {
            out.println("No characters inside.");
            return null;
        }
        for (int i = 0; i < characters.size(); i++) {
            out.println((i + 1) + ". " + characters.get(i).getName());
        }
        out.print("Select character number (1-" + characters.size() + "): ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= characters.size()) {
                out.println("Invalid character number.");
                return null;
            }
            return characters.get(index);
        } catch (NumberFormatException e) {
            out.println("Please enter a valid number.");
            return null;
        }
    }

    private Building selectBuildingFromMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        List<Building> sorted = getSortedBuildings(buildings);
        if (sorted.isEmpty()) {
            out.println("No buildings available.");
            return null;
        }
        displaySortedBuildingsCharacteristics(sorted, out);
        out.print("Select building number (1-" + sorted.size() + "): ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= sorted.size()) {
                out.println("Invalid building number.");
                return null;
            }
            return sorted.get(index);
        } catch (NumberFormatException e) {
            out.println("Please enter a valid number.");
            return null;
        }
    }

    private void validateBuildingList(List<Building> buildings) {
        if (buildings == null) {
            throw new IllegalArgumentException("Buildings list cannot be null");
        }
        for (Building building : buildings) {
            if (building == null) {
                throw new IllegalArgumentException("Buildings list cannot contain null elements");
            }
        }
    }

    private void quickSort(List<Building> buildings, int low, int high) {
        if (low < high) {
            int partitionIndex = partition(buildings, low, high);
            quickSort(buildings, low, partitionIndex);
            quickSort(buildings, partitionIndex + 1, high);
        }
    }

    private int partition(List<Building> buildings, int low, int high) {
        Building pivot = buildings.get(low + (high - low) / 2);
        int i = low - 1;
        int j = high + 1;
        while (true) {
            do {
                i++;
            } while (compareBuildings(buildings.get(i), pivot) < 0);

            do {
                j--;
            } while (compareBuildings(buildings.get(j), pivot) > 0);

            if (i >= j) {
                return j;
            }
            Building temp = buildings.get(i);
            buildings.set(i, buildings.get(j));
            buildings.set(j, temp);
        }
    }
}
