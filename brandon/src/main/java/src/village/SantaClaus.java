package src.village;

import src.batiments.Batiment;
import src.personnages.Personnage;

public final class SantaClaus {

    private static final SantaClaus INSTANCE = new SantaClaus();

    private SantaClaus() {
    }

    public static SantaClaus getInstance() {
        return INSTANCE;
    }

    public void inspectBuilding(Batiment building) {
        System.out.println(building);
        System.out.println(building.getCaracteristiquesPersonnages());
    }

    public void requestMaintenance(Batiment building) {
        building.entretenirBatiment();
    }

    public void transferCharacter(Personnage character, Batiment origin, Batiment destination) {
        if (origin == destination || !origin.getLstPersonnages().contains(character)) {
            throw new IllegalArgumentException("This character cannot be transferred");
        }
        destination.accueillirPersonnage(character);
        origin.getLstPersonnages().remove(character);
        origin.updateNbPersonnages();
    }
}
