package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Chalet;
import src.buildings.Enclosure;
import src.buildings.PostOffice;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.humanoids.PostmasterElf;
import src.events.MatingSeason;
import src.events.Prank;
import src.village.Place;
import src.village.Zone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de la saison des amours et de l'organisation du village en zones, lieux et bâtiments.
 * Un événement annoncé dans une zone descend vers ses lieux, puis vers leurs bâtiments, puis vers les personnages abonnés.
 */
class MatingSeasonAndVillageTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private Pack pack;
    private Enclosure<Werewolf> werewolfEnclosure;

    /**
     * Crée la zone, les lieux, les bâtiments et les loups-garous utilisés par les tests.
     */
    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 28);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 26);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);

        pack = new Pack("NorthernPack", new AlphaCouple(maleAlpha, femaleAlpha));
        werewolfEnclosure = new Enclosure<>(300f, 10, false, Werewolf.class);
    }

    /**
     * Vérifie que les loups-garous ne peuvent s'accoupler qu'après l'annonce de la saison des amours, et plus après sa fin.
     * La saison est un événement ({@code MatingSeason}) qui change l'état du loup-garou et de sa meute quand il est perçu,
     * au lieu d'une variable globale.
     */
    @Test
    void testWerewolvesCanOnlyMateDuringMatingSeasonEvent() {
        werewolfEnclosure.welcomeCharacter(maleAlpha);
        werewolfEnclosure.welcomeCharacter(femaleAlpha);

        // Avant la saison des amours -> la reproduction est interdite
        assertFalse(pack.isMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());

        // Début de MatingSeason annoncé dans l'enclos -> la reproduction devient possible
        MatingSeason startEvent = MatingSeason.start();
        werewolfEnclosure.announceEvent(startEvent);

        assertTrue(startEvent.isActive());
        assertTrue(pack.isMatingSeason());
        assertTrue(maleAlpha.isInMatingSeason());
        assertTrue(femaleAlpha.isInMatingSeason());

        int sizeBefore = pack.getWerewolfSet().size();
        assertDoesNotThrow(() -> pack.getAlphaCouple().reproduction());
        assertTrue(pack.getWerewolfSet().size() > sizeBefore);

        // Fin de MatingSeason annoncée -> la reproduction est de nouveau interdite
        MatingSeason endEvent = MatingSeason.end();
        werewolfEnclosure.announceEvent(endEvent);

        assertFalse(endEvent.isActive());
        assertFalse(pack.isMatingSeason());
        assertFalse(maleAlpha.isInMatingSeason());
        assertFalse(femaleAlpha.isInMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());
    }

    /**
     * Vérifie qu'un loup-garou hors du bâtiment ne reçoit pas l'annonce de la saison des amours.
     * L'événement passe par l'Observateur du bâtiment ; seuls les abonnés le reçoivent.
     */
    @Test
    void testUnsubscribedWerewolvesOutsideBuildingDoNotReceiveMatingSeasonEvent() {
        werewolfEnclosure.welcomeCharacter(maleAlpha);
        maleAlpha.leaveBuilding();

        werewolfEnclosure.announceEvent(new MatingSeason());

        assertFalse(pack.isMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());
    }

    /**
     * Vérifie qu'une zone contient des lieux, et qu'un lieu contient des bâtiments dans la limite de sa capacité.
     * Les liens sont gardés des deux côtés (le lieu connaît sa zone, le bâtiment connaît son lieu) ; le test vérifie qu'ils restent d'accord.
     */
    @Test
    void testZoneContainsPlacesAndPlacesContainBuildingsWithinCapacity() {
        Zone northernZone = new Zone("Northern Forest");
        Place wolfValley = new Place("Wolf Valley", 2);
        Place villageSquare = new Place("Village Square", 1);

        northernZone.addPlace(wolfValley);
        northernZone.addPlace(villageSquare);

        assertEquals("Northern Forest", northernZone.getName());
        assertEquals(2, northernZone.getNbPlaces());
        assertTrue(northernZone.containsPlace(wolfValley));
        assertSame(northernZone, wolfValley.getZone());

        PostOffice postOffice = new PostOffice(80f, 5);
        Chalet maleChalet = new Chalet(90f, 6, Sex.MALE);

        wolfValley.addBuilding(werewolfEnclosure);
        wolfValley.addBuilding(maleChalet);
        assertEquals("Wolf Valley", wolfValley.getName());
        assertEquals(2, wolfValley.getBuildingCapacity());
        assertEquals(2, wolfValley.getNbBuildings());
        assertTrue(wolfValley.isFull());
        assertSame(wolfValley, werewolfEnclosure.getPlace());

        // Dépasser la capacité en bâtiments du lieu lève une exception
        assertThrows(IllegalArgumentException.class, () -> wolfValley.addBuilding(postOffice));

        // Ajouter postOffice à villageSquare (capacité 1) réussit
        villageSquare.addBuilding(postOffice);
        assertEquals(1, villageSquare.getNbBuildings());
        assertTrue(villageSquare.isFull());

        // Retirer un bâtiment libère de la place et efface le lien du bâtiment vers le lieu
        wolfValley.removeBuilding(maleChalet);
        assertFalse(wolfValley.isFull());
        assertNull(maleChalet.getPlace());
    }

    /**
     * Vérifie qu'un événement annoncé dans la zone passe par ses lieux et ses bâtiments jusqu'aux personnages présents.
     * Chaque niveau transmet au niveau du dessous ; personne n'a besoin de connaître tous les personnages du village.
     */
    @Test
    void testZoneEventPropagatesThroughPlacesAndBuildingsToSubscribedCharacters() {
        Place wolfValley = new Place("Wolf Valley", 3);
        Place elfDistrict = new Place("Elf District", 2);
        Zone christmasZone = new Zone("Christmas Realm", List.of(wolfValley, elfDistrict));

        PostOffice postOffice = new PostOffice(100f, 5);
        PostmasterElf elf = new PostmasterElf("Alabaster", Sex.MALE, 120);

        wolfValley.addBuilding(werewolfEnclosure);
        elfDistrict.addBuilding(postOffice);

        werewolfEnclosure.welcomeCharacter(maleAlpha);
        werewolfEnclosure.welcomeCharacter(femaleAlpha);
        postOffice.welcomeCharacter(elf);

        // Annoncer MatingSeason dans toute la zone atteint les loups-garous de wolfValley
        christmasZone.announceEvent(MatingSeason.start());

        assertTrue(pack.isMatingSeason());
        assertDoesNotThrow(() -> pack.getAlphaCouple().reproduction());
        assertEquals(1, elf.getReceivedEvents().size());

        // Annoncer une farce au niveau du lieu n'atteint que les bâtiments d'elfDistrict
        int elfMagicBefore = elf.getMagicIndicator();
        elfDistrict.announceEvent(new Prank(Prank.Type.MAGIC_MILK));
        assertEquals(elfMagicBefore + 1, elf.getMagicIndicator());
    }

    /**
     * Vérifie que les mauvaises données sont refusées : nom vide, lieu ou bâtiment ajouté deux fois, capacité dépassée.
     * Chaque méthode d'ajout vérifie avant d'ajouter, et lève une exception au lieu de laisser un état faux.
     */
    @Test
    void testZoneAndPlaceValidationErrors() {
        assertThrows(IllegalArgumentException.class, () -> new Zone(""));
        assertThrows(IllegalArgumentException.class, () -> new Zone(null));
        assertThrows(IllegalArgumentException.class, () -> new Place(" ", 2));
        assertThrows(IllegalArgumentException.class, () -> new Place("Valid", -1));

        Zone z1 = new Zone("Zone 1");
        Zone z2 = new Zone("Zone 2");
        Place p = new Place("Place 1", 2);

        z1.addPlace(p);
        assertThrows(IllegalArgumentException.class, () -> z1.addPlace(p));
        assertThrows(IllegalArgumentException.class, () -> z2.addPlace(p));

        z1.removePlace(p);
        assertNull(p.getZone());
        assertDoesNotThrow(() -> z2.addPlace(p));
    }
}
