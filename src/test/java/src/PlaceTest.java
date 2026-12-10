package src;

import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.village.Place;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlaceTest {

    @Test
    void displaysVillageBuildingsCharactersLimitsAndMissingSanta() {
        Place village = new Place("Village de Noël", 2);
        Building postOffice = new Building(200f, 50);
        Character elf = new Character("Flocon", Sex.MALE, 120);

        village.addBuilding(postOffice);
        postOffice.welcomeCharacter(elf);

        String display = village.toString();
        assertTrue(display.contains("Building"));
        assertTrue(display.contains("Flocon"));
        assertTrue(display.contains("200.0"));
        assertTrue(display.contains("1000.0 m²"));
        assertTrue(display.contains("personnages=1/50"));
        assertTrue(display.contains("Le père noël n'est pas arrivé"));
    }

    @Test
    void refusesBuildingsThatExceedTheMaximumCombinedSurface() {
        Place village = new Place("Village de Noël", 2);
        village.addBuilding(new Building(600f, 10));

        assertThrows(IllegalArgumentException.class, () -> village.addBuilding(new Building(401f, 10)));
    }

    @Test
    void refusesTheFiftyFirstCharacterInTheVillage() {
        Place village = new Place("Village de Noël", 1);
        Building hall = new Building(100f, 51);
        village.addBuilding(hall);

        for (int i = 0; i < 50; i++) {
            hall.welcomeCharacter(new Character("Personnage" + i, Sex.MALE, 20));
        }

        assertThrows(IllegalArgumentException.class,
                () -> hall.welcomeCharacter(new Character("Personnage50", Sex.MALE, 20)));
    }

    @Test
    void refusesNewPackMembersWhenTheVillageIsFull() {
        Place village = new Place("Village de Noël", 1);
        Werewolf alphaMale = new Werewolf("AlphaMale", Sex.MALE, 20);
        Werewolf alphaFemale = new Werewolf("AlphaFemale", Sex.FEMALE, 20);
        alphaMale.setDominationRank(HierarchyRank.ALPHA);
        alphaFemale.setDominationRank(HierarchyRank.ALPHA);
        Pack pack = new Pack("Pack", new AlphaCouple(alphaMale, alphaFemale));
        village.addPack(pack);

        Building hall = new Building(100f, 48);
        village.addBuilding(hall);
        for (int i = 0; i < 48; i++) {
            hall.welcomeCharacter(new Character("Personnage" + i, Sex.MALE, 20));
        }

        assertThrows(IllegalArgumentException.class,
                () -> pack.addWerewolf(new Werewolf("Renfort", Sex.MALE, 20)));
        assertThrows(IllegalArgumentException.class,
                () -> pack.addABaby(new Werewolf("Louveteau", Sex.MALE, 0)));
    }
}