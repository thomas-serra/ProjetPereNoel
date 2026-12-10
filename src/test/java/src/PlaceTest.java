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

/**
 * Tests des limites d'un lieu : 1000 m² de bâtiments et 50 personnages au plus.
 * Les limites sont des constantes de {@code Place} ({@code MAXIMUM_SURFACE}, {@code MAXIMUM_CHARACTERS}).
 */
class PlaceTest {

    /**
     * Vérifie que l'affichage d'un lieu montre ses bâtiments, ses personnages, ses limites,
     * et que le Père Noël n'est pas arrivé s'il n'a pas sa maison.
     * La présence du Père Noël n'est pas un attribut, elle est déduite de la présence de sa maison ;
     * le test vérifie que l'affichage utilise bien cette déduction.
     */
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

    /**
     * Vérifie qu'un bâtiment est refusé si la superficie totale dépasserait 1000 m².
     * La superficie est vérifiée avant l'ajout, pour que le lieu ne soit jamais dans un état faux.
     */
    @Test
    void refusesBuildingsThatExceedTheMaximumCombinedSurface() {
        Place village = new Place("Village de Noël", 2);
        village.addBuilding(new Building(600f, 10));

        assertThrows(IllegalArgumentException.class, () -> village.addBuilding(new Building(401f, 10)));
    }

    /**
     * Vérifie que le 51e personnage est refusé.
     * Les personnages sont comptés dans un {@code LinkedHashSet}, pour ne pas compter deux fois le même ;
     * le test vérifie que la limite tombe au bon personnage.
     */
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

    /**
     * Vérifie qu'une meute ne peut ni accueillir un nouveau membre ni un bébé quand le lieu est plein.
     * La meute demande à son lieu de vérifier la place avant d'ajouter un loup-garou,
     * car les loups-garous comptent aussi dans la limite.
     */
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