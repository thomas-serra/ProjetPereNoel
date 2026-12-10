package src.village;

import src.buildings.Building;
import src.characters.Character;

import java.util.List;
import java.util.Scanner;

public class SantaClausMenu {
    private final SantaClaus santaClaus = SantaClaus.getInstance();
    private final List<Building> buildings;
    private final Scanner scanner;

    public SantaClausMenu(List<Building> buildings, Scanner scanner) {
        this.buildings = buildings;
        this.scanner = scanner;
    }

    public void run() {
        int choice;
        do {
            System.out.println("1. Inspect a building");
            System.out.println("2. Request the maintenance of a building");
            System.out.println("3. Transfer a character");
            System.out.println("0. Quit");
            choice = readNumber(0, 3);
            try {
                switch (choice) {
                    case 1 -> santaClaus.inspectBuilding(chooseBuilding());
                    case 2 -> santaClaus.requestMaintenance(chooseBuilding());
                    case 3 -> transferCharacter();
                    default -> {
                    }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        } while (choice != 0);
    }

    private void transferCharacter() {
        Building origin = chooseBuilding();
        List<Character> characters = origin.getLstCharacters();
        if (characters.isEmpty()) {
            throw new IllegalStateException("There is nobody in this building");
        }
        for (int i = 0; i < characters.size(); i++) {
            System.out.println((i + 1) + ". " + characters.get(i).getName());
        }
        Character character = characters.get(readNumber(1, characters.size()) - 1);
        Building destination = chooseBuilding();
        santaClaus.transferCharacter(character, origin, destination);
    }

    private Building chooseBuilding() {
        if (buildings.isEmpty()) {
            throw new IllegalStateException("There is no building");
        }
        for (int i = 0; i < buildings.size(); i++) {
            System.out.println((i + 1) + ". " + buildings.get(i).getClass().getSimpleName());
        }
        return buildings.get(readNumber(1, buildings.size()) - 1);
    }

    private int readNumber(int min, int max) {
        while (true) {
            System.out.print("Your choice (" + min + "-" + max + "): ");
            if (!scanner.hasNextLine()) {
                return min;
            }
            String line = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                System.out.println(line + " is not a number");
                continue;
            }
            System.out.println("Choose a number between " + min + " and " + max);
        }
    }
}
