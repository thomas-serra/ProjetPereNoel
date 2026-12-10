package src;

import org.example.Main;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.buildings.Chalet;
import src.buildings.Confectionery;
import src.buildings.PostOffice;
import src.characters.Character.Sex;
import src.characters.humanoids.PostmasterElf;
import src.village.Place;
import src.village.SantaClaus;
import src.village.Zone;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des bâtiments, de leur tri et du menu du Père Noël.
 * Le Père Noël est un Singleton ; le tri est un tri rapide (Quicksort) écrit à la main, avec {@code compareBuildings()}.
 */
class SantaClausBuildingSortAndMenuTest {

    private SantaClaus santa;

    /**
     * Récupère le Père Noël, qui est unique (Singleton).
     */
    @BeforeEach
    void setUp() {
        santa = SantaClaus.getInstance();
    }

    /**
     * Vérifie le nom, la propreté et la durabilité d'un bâtiment, par défaut et quand on les choisit.
     * Sans nom donné, le bâtiment prend le nom de sa classe ; il est donc toujours possible de le trier par nom.
     */
    @Test
    void testBuildingDefaultAndCustomNameCleanlinessAndDurability() {
        Chalet defaultChalet = new Chalet(80f, 4, Sex.MALE);
        assertEquals("Chalet", defaultChalet.getName());
        assertEquals(100.0, defaultChalet.getCleanlinessDegree());
        assertEquals(Building.Cleanliness.GOOD, defaultChalet.getCleanlinessStatus());
        assertEquals(100.0, defaultChalet.getDurability());

        Building custom = new Building("Workshop", 120f, 10, 30.0, 55.0);
        assertEquals("Workshop", custom.getName());
        assertEquals(120f, custom.getSurface());
        assertEquals(10, custom.getCapacity());
        assertEquals(30.0, custom.getCleanlinessDegree());
        assertEquals(Building.Cleanliness.BAD, custom.getCleanlinessStatus());
        assertEquals(55.0, custom.getDurability());

        custom.setCleanlinessDegree(60.0);
        assertEquals(Building.Cleanliness.CORRECT, custom.getCleanlinessStatus());

        custom.repairBuilding();
        assertEquals(85.0, custom.getDurability());
        custom.repairBuilding();
        assertEquals(100.0, custom.getDurability());
        assertThrows(IllegalArgumentException.class, custom::repairBuilding);

        String characteristics = custom.getCharacteristics();
        assertTrue(characteristics.contains("Workshop"));
        assertTrue(characteristics.contains("cleanliness=60.0"));
        assertTrue(characteristics.contains("durability=100.0"));
    }

    /**
     * Vérifie qu'un nom vide, une propreté ou une durabilité hors de 0 à 100 sont refusés.
     * Les setters vérifient les bornes, car le tri et l'état de propreté comptent sur des valeurs entre 0 et 100.
     */
    @Test
    void testBuildingValidationErrors() {
        Building building = new Building(50f, 2);
        assertThrows(IllegalArgumentException.class, () -> building.setName(null));
        assertThrows(IllegalArgumentException.class, () -> building.setName("   "));
        assertThrows(IllegalArgumentException.class, () -> building.setCleanlinessDegree(-1));
        assertThrows(IllegalArgumentException.class, () -> building.setCleanlinessDegree(101));
        assertThrows(IllegalArgumentException.class, () -> building.setCleanlinessDegree(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> building.setDurability(-0.1));
        assertThrows(IllegalArgumentException.class, () -> building.setDurability(100.1));
        assertThrows(IllegalArgumentException.class, () -> building.setDurability(Double.NaN));
    }

    /**
     * Vérifie que le tri rapide range les bâtiments par nom, puis par propreté, puis par durabilité.
     * La comparaison est dans une seule méthode, {@code compareBuildings()}, séparée du tri ; on peut changer l'ordre sans toucher au tri.
     */
    @Test
    void testQuickSortByNameThenCleanlinessThenDurability() {
        Building workshopCleanStrong = new Building("Workshop", 100f, 5, 90.0, 95.0);
        Building workshopDirtyWeak = new Building("Workshop", 100f, 5, 20.0, 30.0);
        Building workshopDirtyStrong = new Building("Workshop", 100f, 5, 20.0, 80.0);
        Building atelier = new Building("atelier", 80f, 4, 70.0, 50.0);
        Building postOffice = new Building("Post Office", 90f, 6, 40.0, 60.0);
        Building workshopMidClean = new Building("Workshop", 100f, 5, 50.0, 10.0);

        List<Building> buildings = new ArrayList<>(List.of(
                workshopCleanStrong,
                workshopDirtyWeak,
                postOffice,
                workshopMidClean,
                atelier,
                workshopDirtyStrong
        ));

        santa.quickSortBuildings(buildings);

        assertEquals(
                List.of(
                        atelier,
                        postOffice,
                        workshopDirtyWeak,
                        workshopDirtyStrong,
                        workshopMidClean,
                        workshopCleanStrong
                ),
                buildings
        );
    }

    /**
     * Vérifie le tri sur les cas limites : liste vide, un seul bâtiment, bâtiments identiques.
     * Le tri rapide utilise la partition de Hoare, qui gère bien les doublons ; le test vérifie qu'il ne boucle pas et ne plante pas.
     */
    @Test
    void testQuickSortEdgeCasesAndDuplicates() {
        List<Building> empty = new ArrayList<>();
        santa.quickSortBuildings(empty);
        assertTrue(empty.isEmpty());

        Building single = new Building("Alpha", 50f, 2, 50.0, 50.0);
        List<Building> singleList = new ArrayList<>(List.of(single));
        santa.quickSortBuildings(singleList);
        assertEquals(List.of(single), singleList);

        Building b1 = new Building("Barn", 40f, 2, 30.0, 40.0);
        Building b2 = new Building("Barn", 40f, 2, 30.0, 40.0);
        Building b3 = new Building("Barn", 40f, 2, 30.0, 20.0);
        Building b4 = new Building("Arcade", 40f, 2, 100.0, 100.0);

        List<Building> reverseSorted = new ArrayList<>(List.of(b1, b2, b3, b4));
        santa.quickSortBuildings(reverseSorted);
        assertEquals(List.of(b4, b3, b1, b2), reverseSorted);

        assertThrows(IllegalArgumentException.class, () -> santa.quickSortBuildings(null));
        List<Building> withNull = new ArrayList<>();
        withNull.add(b1);
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> santa.quickSortBuildings(withNull));
    }

    /**
     * Vérifie qu'on peut trier les bâtiments d'un lieu et ceux de toute une zone.
     * Les deux versions rassemblent d'abord les bâtiments dans une liste, puis réutilisent le même tri.
     */
    @Test
    void testGetSortedBuildingsFromPlaceAndZone() {
        Place north = new Place("North", 3);
        Place south = new Place("South", 2);

        PostOffice po = new PostOffice(100f, 5);
        po.setName("Post Office");
        po.setCleanlinessDegree(60.0);
        po.setDurability(90.0);

        Confectionery confDirty = new Confectionery(90f, 4);
        confDirty.setName("Confectionery");
        confDirty.setCleanlinessDegree(15.0);
        confDirty.setDurability(70.0);

        Confectionery confClean = new Confectionery(90f, 4);
        confClean.setName("Confectionery");
        confClean.setCleanlinessDegree(80.0);
        confClean.setDurability(30.0);

        north.addBuilding(po);
        north.addBuilding(confClean);
        south.addBuilding(confDirty);

        Zone zone = new Zone("Santa Zone", List.of(north, south));

        List<Building> sortedPlace = santa.getSortedBuildings(north);
        assertEquals(List.of(confClean, po), sortedPlace);

        List<Building> sortedZone = santa.getSortedBuildings(zone);
        assertEquals(List.of(confDirty, confClean, po), sortedZone);

        assertThrows(IllegalArgumentException.class, () -> santa.getSortedBuildings((Place) null));
        assertThrows(IllegalArgumentException.class, () -> santa.getSortedBuildings((Zone) null));
    }

    /**
     * Vérifie les choix du menu : afficher, inspecter, entretenir, réparer et quitter.
     * L'entrée et la sortie du menu sont passées en paramètres, ce qui permet de le tester sans clavier.
     */
    @Test
    void testInteractiveSantaMenuDisplayInspectMaintainRepairAndExit() {
        PostOffice postOffice = new PostOffice(120f, 10);
        postOffice.setName("Post Office");
        postOffice.setCleanlinessDegree(40.0);
        postOffice.setDurability(50.0);

        PostmasterElf elf = new PostmasterElf("Alabaster", Sex.MALE, 120);
        postOffice.welcomeCharacter(elf);

        Building atelier = new Building("Atelier", 80f, 4, 20.0, 60.0);

        List<Building> buildings = List.of(postOffice, atelier);

        String simulatedInput = String.join(System.lineSeparator(),
                "1",        // affiche les caractéristiques triées
                "2", "2",   // inspecte le n°2 (Post Office)
                "3", "1",   // entretient le n°1 (Atelier : 20 -> 50)
                "4", "1",   // répare le n°1 (Atelier : 60 -> 90)
                "9",        // choix invalide
                "0"         // exit
        ) + System.lineSeparator();

        ByteArrayInputStream in = new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        santa.openMenu(buildings, new Scanner(in, StandardCharsets.UTF_8), out);

        String output = outBytes.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("=== Santa Claus Menu ==="));
        assertTrue(output.contains("1. Atelier"));
        assertTrue(output.contains("2. Post Office"));
        assertTrue(output.indexOf("1. Atelier") < output.indexOf("2. Post Office"));
        assertTrue(output.contains("Alabaster"));
        assertEquals(50.0, atelier.getCleanlinessDegree());
        assertEquals(90.0, atelier.getDurability());
        assertTrue(output.contains("Invalid choice."));
        assertTrue(output.contains("Exiting Santa Claus menu."));
    }

    /**
     * Vérifie que le menu supporte une liste vide et les mauvaises saisies sans planter.
     * Les erreurs de saisie sont attrapées et affichées comme messages, pour que le menu continue.
     */
    @Test
    void testMenuHandlesEmptyListAndInvalidSelectionsGracefully() {
        String simulatedInput = String.join(System.lineSeparator(),
                "1",
                "2",
                "0"
        ) + System.lineSeparator();

        ByteArrayInputStream in = new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        santa.openMenu(List.of(), new Scanner(in, StandardCharsets.UTF_8), out);

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("No buildings to display."));
        assertTrue(output.contains("No buildings available."));
        assertTrue(output.contains("Exiting Santa Claus menu."));
    }

    /**
     * Vérifie que les 10 bâtiments du village de départ sont triés dans le bon ordre.
     * Le village est créé par une méthode à part ({@code Main.createDefaultVillage()}), ce qui permet de le tester sans lancer le menu.
     */
    @Test
    void testDefaultVillageFromMainSortsCorrectly() {
        Zone village = Main.createDefaultVillage();
        List<Building> sorted = santa.getSortedBuildings(village);

        assertEquals(10, sorted.size());
        // Les deux premiers s'appellent tous les deux "Chalet", avec une propreté de 25.0 ; la durabilité 40.0 doit passer avant 70.0
        assertEquals("Chalet", sorted.get(0).getName());
        assertEquals(40.0, sorted.get(0).getDurability());
        assertEquals("Chalet", sorted.get(1).getName());
        assertEquals(70.0, sorted.get(1).getDurability());

        // Les autres sont dans l'ordre alphabétique : Clock Tower, Confectionery, House of Santa Claus, Magic School, Post Office, Reindeer Enclosure, Reserve, Workshop
        assertEquals("Clock Tower", sorted.get(2).getName());
        assertEquals("Confectionery", sorted.get(3).getName());
        assertEquals("House of Santa Claus", sorted.get(4).getName());
        assertEquals("Magic School", sorted.get(5).getName());
        assertEquals("Post Office", sorted.get(6).getName());
        assertEquals("Reindeer Enclosure", sorted.get(7).getName());
        assertEquals("Reserve", sorted.get(8).getName());
        assertEquals("Workshop", sorted.get(9).getName());
    }
}
