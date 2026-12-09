package src.village;

import src.buildings.Building;
import src.characters.Character;

public final class SantaClaus {

    private static final SantaClaus INSTANCE = new SantaClaus();

    private SantaClaus() {
    }

    public static SantaClaus getInstance() {
        return INSTANCE;
    }

    public void inspectBuilding(Building building) {
        System.out.println(building);
        System.out.println(building.getCharacteristicsCharacters());
    }

    public void requestMaintenance(Building building) {
        building.maintainBuilding();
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
}
