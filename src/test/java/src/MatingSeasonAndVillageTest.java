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

class MatingSeasonAndVillageTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private Pack pack;
    private Enclosure<Werewolf> werewolfEnclosure;

    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 28);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 26);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);

        pack = new Pack("NorthernPack", new AlphaCouple(maleAlpha, femaleAlpha));
        werewolfEnclosure = new Enclosure<>(300f, 10, false, Werewolf.class);
    }

    @Test
    void testWerewolvesCanOnlyMateDuringMatingSeasonEvent() {
        werewolfEnclosure.welcomeCharacter(maleAlpha);
        werewolfEnclosure.welcomeCharacter(femaleAlpha);

        // Before mating season -> reproduction is forbidden
        assertFalse(pack.isMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());

        // MatingSeason start event announced in the enclosure -> reproduction becomes possible
        MatingSeason startEvent = MatingSeason.start();
        werewolfEnclosure.announceEvent(startEvent);

        assertTrue(startEvent.isActive());
        assertTrue(pack.isMatingSeason());
        assertTrue(maleAlpha.isInMatingSeason());
        assertTrue(femaleAlpha.isInMatingSeason());

        int sizeBefore = pack.getWerewolfSet().size();
        assertDoesNotThrow(() -> pack.getAlphaCouple().reproduction());
        assertTrue(pack.getWerewolfSet().size() > sizeBefore);

        // MatingSeason end event announced -> reproduction is forbidden again
        MatingSeason endEvent = MatingSeason.end();
        werewolfEnclosure.announceEvent(endEvent);

        assertFalse(endEvent.isActive());
        assertFalse(pack.isMatingSeason());
        assertFalse(maleAlpha.isInMatingSeason());
        assertFalse(femaleAlpha.isInMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());
    }

    @Test
    void testUnsubscribedWerewolvesOutsideBuildingDoNotReceiveMatingSeasonEvent() {
        werewolfEnclosure.welcomeCharacter(maleAlpha);
        maleAlpha.leaveBuilding();

        werewolfEnclosure.announceEvent(new MatingSeason());

        assertFalse(pack.isMatingSeason());
        assertThrows(IllegalStateException.class, () -> pack.getAlphaCouple().reproduction());
    }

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

        // Exceeding the place's building capacity throws an exception
        assertThrows(IllegalArgumentException.class, () -> wolfValley.addBuilding(postOffice));

        // Adding postOffice to villageSquare (capacity 1) succeeds
        villageSquare.addBuilding(postOffice);
        assertEquals(1, villageSquare.getNbBuildings());
        assertTrue(villageSquare.isFull());

        // Removing a building frees capacity and clears the back-reference
        wolfValley.removeBuilding(maleChalet);
        assertFalse(wolfValley.isFull());
        assertNull(maleChalet.getPlace());
    }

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

        // Announcing MatingSeason across the entire Zone reaches the werewolves in wolfValley
        christmasZone.announceEvent(MatingSeason.start());

        assertTrue(pack.isMatingSeason());
        assertDoesNotThrow(() -> pack.getAlphaCouple().reproduction());
        assertEquals(1, elf.getReceivedEvents().size());

        // Announcing a Prank at the Place level only reaches buildings in elfDistrict
        int elfMagicBefore = elf.getMagicIndicator();
        elfDistrict.announceEvent(new Prank(Prank.Type.MAGIC_MILK));
        assertEquals(elfMagicBefore + 1, elf.getMagicIndicator());
    }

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
