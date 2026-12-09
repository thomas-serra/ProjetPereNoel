package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.village.Place;
import src.village.Zone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColonyTest {

    private Pack pack1;
    private Pack pack2;
    private Pack rivalPack;
    private Colony northColony;
    private Colony southColony;
    private Zone northZone;
    private Place valleyPlace;
    private Place ridgePlace;
    private Place plainPlace;

    private Pack createPack(String packName, String maleName, String femaleName) {
        Werewolf male = new Werewolf(maleName, Sex.MALE, 28);
        male.setDominationRank(HierarchyRank.ALPHA);
        Werewolf female = new Werewolf(femaleName, Sex.FEMALE, 26);
        female.setDominationRank(HierarchyRank.ALPHA);
        return new Pack(packName, new AlphaCouple(male, female));
    }

    @BeforeEach
    void setUp() {
        pack1 = createPack("SnowWolves", "Fenrir", "Luna");
        pack2 = createPack("FrostFangs", "Ragnar", "Freya");
        rivalPack = createPack("EmberClaws", "Skoll", "Hati");

        northColony = new Colony("Northern Colony");
        southColony = new Colony("Southern Colony");

        northZone = new Zone("Northern Forest");
        valleyPlace = new Place("Wolf Valley", 2);
        ridgePlace = new Place("Frozen Ridge", 2);
        plainPlace = new Place("Snowy Plain", 2);

        northZone.addPlace(valleyPlace);
        northZone.addPlace(ridgePlace);
        northZone.addPlace(plainPlace);
    }

    @Test
    void testColonyContainsPacksAndPreventsBelongingToTwoColonies() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);

        assertEquals(2, northColony.getNbPacks());
        assertTrue(northColony.containsPack(pack1));
        assertTrue(northColony.containsPack(pack2));
        assertSame(northColony, pack1.getColony());
        assertSame(northColony, pack2.getColony());
        assertEquals(4, northColony.getAllWerewolves().size());

        // A pack cannot belong to two colonies at once
        assertThrows(IllegalArgumentException.class, () -> southColony.addPack(pack1));
    }

    @Test
    void testPackCanOnlyBeInOnePlaceAtATime() {
        valleyPlace.addPack(pack1);

        assertSame(valleyPlace, pack1.getPlace());
        assertSame(pack1, valleyPlace.getPack());
        assertTrue(valleyPlace.hasPack());

        // Trying to place the same pack in a second place without leaving fails
        assertThrows(IllegalArgumentException.class, () -> ridgePlace.addPack(pack1));
        assertThrows(IllegalArgumentException.class, () -> pack1.setPlace(ridgePlace));

        // Moving cleanly via moveToPlace detaches from the old place and attaches to the new place
        pack1.moveToPlace(ridgePlace);
        assertNull(valleyPlace.getPack());
        assertFalse(valleyPlace.hasPack());
        assertSame(ridgePlace, pack1.getPlace());
        assertSame(pack1, ridgePlace.getPack());
    }

    @Test
    void testPlaceCannotContainASecondPack() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);

        valleyPlace.addPack(pack1);

        // Even a pack from the SAME colony cannot share the same place
        assertThrows(IllegalArgumentException.class, () -> valleyPlace.addPack(pack2));
        assertThrows(IllegalArgumentException.class, () -> pack2.setPlace(valleyPlace));
        assertThrows(IllegalArgumentException.class, () -> pack2.moveToPlace(valleyPlace));
        assertSame(pack1, valleyPlace.getPack());
        assertNull(pack2.getPlace());
    }

    @Test
    void testPacksOfSameColonyCanOccupyDifferentPlacesInSameZone() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);

        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        assertSame(northColony, northZone.getColony());
        assertEquals(List.of(pack1, pack2), northZone.getPacks());
    }

    @Test
    void testPackFromAnotherColonyCannotEnterSameZoneViaPlace() {
        northColony.addPack(pack1);
        southColony.addPack(rivalPack);

        valleyPlace.addPack(pack1);

        // rivalPack belongs to southColony -> forbidden in northZone!
        assertThrows(IllegalArgumentException.class, () -> ridgePlace.addPack(rivalPack));
        assertThrows(IllegalArgumentException.class, () -> rivalPack.setPlace(ridgePlace));
        assertNull(rivalPack.getPlace());
        assertNull(ridgePlace.getPack());
    }

    @Test
    void testPackFromAnotherColonyCannotEnterSameZoneViaAddPlaceToZone() {
        northColony.addPack(pack1);
        southColony.addPack(rivalPack);

        valleyPlace.addPack(pack1);

        Place externalPlace = new Place("Border Woods", 2);
        externalPlace.addPack(rivalPack);

        // Adding a place containing a rival colony's pack into northZone is forbidden
        assertThrows(IllegalArgumentException.class, () -> northZone.addPlace(externalPlace));
        assertFalse(northZone.containsPlace(externalPlace));
        assertNull(externalPlace.getZone());
    }

    @Test
    void testPackFromAnotherColonyCannotBeCreatedInSameZoneViaColonyAddPack() {
        // Both packs placed in northZone before any colony is assigned
        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        // Assigning pack1 to northColony enrolls all packs in northZone into northColony
        northColony.addPack(pack1);

        assertSame(northColony, pack1.getColony());
        assertSame(northColony, pack2.getColony());
        assertTrue(northColony.containsPack(pack2));

        // Trying to claim pack2 for southColony fails
        assertThrows(IllegalArgumentException.class, () -> southColony.addPack(pack2));
    }

    @Test
    void testUncolonizedPackEnteringColonizedZoneAutomaticallyJoinsZoneColony() {
        northColony.addPack(pack1);
        valleyPlace.addPack(pack1);

        // pack2 has no colony yet when entering ridgePlace in northZone
        ridgePlace.addPack(pack2);

        // All packs in northZone belong to northColony
        assertSame(northColony, pack2.getColony());
        assertTrue(northColony.containsPack(pack2));
    }

    @Test
    void testFailedMoveToRivalZoneKeepsOriginalPlace() {
        Zone southZone = new Zone("Southern Tundra");
        Place tundraPlace1 = new Place("Tundra 1", 1);
        Place tundraPlace2 = new Place("Tundra 2", 1);
        southZone.addPlace(tundraPlace1);
        southZone.addPlace(tundraPlace2);

        northColony.addPack(pack1);
        southColony.addPack(rivalPack);

        valleyPlace.addPack(pack1);
        tundraPlace1.addPack(rivalPack);

        // pack1 (northColony) cannot move into tundraPlace2 (southZone occupied by southColony)
        assertThrows(IllegalArgumentException.class, () -> pack1.moveToPlace(tundraPlace2));

        // pack1 remains safely in valleyPlace
        assertSame(valleyPlace, pack1.getPlace());
        assertSame(pack1, valleyPlace.getPack());
    }

    @Test
    void testCannotRemovePackFromColonyWhileStillSharingZoneWithColony() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);
        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        // Cannot remove pack1 from northColony while it is still in northZone alongside pack2
        assertThrows(IllegalStateException.class, () -> northColony.removePack(pack1));

        // Once pack1 leaves its place in northZone, it can leave northColony
        pack1.leavePlace();
        assertDoesNotThrow(() -> northColony.removePack(pack1));
        assertNull(pack1.getColony());
    }

    @Test
    void testShowWerewolvesDisplaysAllWerewolvesOfAllPacks() {
        Werewolf extraMember = new Werewolf("Bjorn", Sex.MALE, 22);
        pack1.addWerewolf(extraMember);

        northColony.addPack(pack1);
        northColony.addPack(pack2);

        java.io.PrintStream originalOut = System.out;
        java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
        try {
            System.setOut(new java.io.PrintStream(captured));
            northColony.showWerewolves();
        } finally {
            System.setOut(originalOut);
        }

        String output = captured.toString();
        assertTrue(output.contains("Northern Colony"));
        assertTrue(output.contains("SnowWolves"));
        assertTrue(output.contains("FrostFangs"));
        for (Werewolf w : northColony.getAllWerewolves()) {
            assertTrue(output.contains(w.getName()), "Missing werewolf in display: " + w.getName());
        }
        assertFalse(output.contains("Skoll"));
    }
}
