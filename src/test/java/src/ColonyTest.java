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

/**
 * Tests des colonies de meutes : toutes les meutes d'une même zone appartiennent à la même colonie,
 * une meute vit dans un seul lieu, et un lieu a au plus une meute.
 * La colonie d'une zone n'est pas gardée dans un attribut : elle est déduite des meutes de ses lieux.
 */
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

    /**
     * Crée les zones, les lieux, les meutes et les colonies utilisés par les tests.
     */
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

    /**
     * Vérifie qu'une colonie contient ses meutes et qu'une meute ne peut pas appartenir à deux colonies.
     * La meute garde une seule référence vers sa colonie ; {@code addPack()} refuse une meute qui en a déjà une autre.
     */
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

        // Une meute ne peut pas appartenir à deux colonies à la fois
        assertThrows(IllegalArgumentException.class, () -> southColony.addPack(pack1));
    }

    /**
     * Vérifie qu'une meute ne peut être que dans un seul lieu à la fois.
     * Le lien est gardé des deux côtés (le lieu connaît la meute, la meute connaît son lieu) ; les deux doivent rester d'accord.
     */
    @Test
    void testPackCanOnlyBeInOnePlaceAtATime() {
        valleyPlace.addPack(pack1);

        assertSame(valleyPlace, pack1.getPlace());
        assertSame(pack1, valleyPlace.getPack());
        assertTrue(valleyPlace.hasPack());

        // Essayer de mettre la même meute dans un deuxième lieu sans quitter le premier échoue
        assertThrows(IllegalArgumentException.class, () -> ridgePlace.addPack(pack1));
        assertThrows(IllegalArgumentException.class, () -> pack1.setPlace(ridgePlace));

        // Se déplacer avec moveToPlace détache bien de l'ancien lieu et rattache au nouveau
        pack1.moveToPlace(ridgePlace);
        assertNull(valleyPlace.getPack());
        assertFalse(valleyPlace.hasPack());
        assertSame(ridgePlace, pack1.getPlace());
        assertSame(pack1, ridgePlace.getPack());
    }

    /**
     * Vérifie qu'un lieu qui a déjà une meute refuse une deuxième meute.
     * Le lieu n'a qu'un seul attribut {@code pack}, et pas une liste ; une deuxième meute écraserait la première.
     */
    @Test
    void testPlaceCannotContainASecondPack() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);

        valleyPlace.addPack(pack1);

        // Même une meute de la MÊME colonie ne peut pas partager le même lieu
        assertThrows(IllegalArgumentException.class, () -> valleyPlace.addPack(pack2));
        assertThrows(IllegalArgumentException.class, () -> pack2.setPlace(valleyPlace));
        assertThrows(IllegalArgumentException.class, () -> pack2.moveToPlace(valleyPlace));
        assertSame(pack1, valleyPlace.getPack());
        assertNull(pack2.getPlace());
    }

    /**
     * Vérifie que des meutes de la même colonie peuvent occuper des lieux différents de la même zone.
     * C'est le cas normal ; le test vérifie que les contrôles ne refusent pas une situation correcte.
     */
    @Test
    void testPacksOfSameColonyCanOccupyDifferentPlacesInSameZone() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);

        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        assertSame(northColony, northZone.getColony());
        assertEquals(List.of(pack1, pack2), northZone.getPacks());
    }

    /**
     * Vérifie qu'une meute d'une autre colonie ne peut pas s'installer dans un lieu de la zone.
     * {@code Place.addPack()} compare la colonie de la meute avec celle de la zone avant de l'installer.
     */
    @Test
    void testPackFromAnotherColonyCannotEnterSameZoneViaPlace() {
        northColony.addPack(pack1);
        southColony.addPack(rivalPack);

        valleyPlace.addPack(pack1);

        // rivalPack appartient à southColony -> interdite dans northZone !
        assertThrows(IllegalArgumentException.class, () -> ridgePlace.addPack(rivalPack));
        assertThrows(IllegalArgumentException.class, () -> rivalPack.setPlace(ridgePlace));
        assertNull(rivalPack.getPlace());
        assertNull(ridgePlace.getPack());
    }

    /**
     * Vérifie qu'on ne peut pas ajouter à la zone un lieu qui a une meute d'une autre colonie.
     * Une meute peut entrer par plusieurs chemins ; la même vérification est faite aussi dans {@code Zone.addPlace()}.
     */
    @Test
    void testPackFromAnotherColonyCannotEnterSameZoneViaAddPlaceToZone() {
        northColony.addPack(pack1);
        southColony.addPack(rivalPack);

        valleyPlace.addPack(pack1);

        Place externalPlace = new Place("Border Woods", 2);
        externalPlace.addPack(rivalPack);

        // Ajouter à northZone un lieu qui contient une meute d'une colonie rivale est interdit
        assertThrows(IllegalArgumentException.class, () -> northZone.addPlace(externalPlace));
        assertFalse(northZone.containsPlace(externalPlace));
        assertNull(externalPlace.getZone());
    }

    /**
     * Vérifie qu'une colonie ne peut pas prendre une meute qui se trouve dans la zone d'une autre colonie.
     * Troisième chemin possible, contrôlé dans {@code Colony.addPack()}.
     */
    @Test
    void testPackFromAnotherColonyCannotBeCreatedInSameZoneViaColonyAddPack() {
        // Les deux meutes sont placées dans northZone avant de recevoir une colonie
        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        // Donner pack1 à northColony fait entrer toutes les meutes de northZone dans northColony
        northColony.addPack(pack1);

        assertSame(northColony, pack1.getColony());
        assertSame(northColony, pack2.getColony());
        assertTrue(northColony.containsPack(pack2));

        // Essayer de prendre pack2 pour southColony échoue
        assertThrows(IllegalArgumentException.class, () -> southColony.addPack(pack2));
    }

    /**
     * Vérifie qu'une meute sans colonie qui entre dans une zone rejoint toute seule la colonie de cette zone.
     * L'ajout se fait automatiquement à l'installation, pour que la règle « une zone = une colonie » reste toujours vraie.
     */
    @Test
    void testUncolonizedPackEnteringColonizedZoneAutomaticallyJoinsZoneColony() {
        northColony.addPack(pack1);
        valleyPlace.addPack(pack1);

        // pack2 n'a pas encore de colonie quand elle entre dans ridgePlace, dans northZone
        ridgePlace.addPack(pack2);

        // Toutes les meutes de northZone appartiennent à northColony
        assertSame(northColony, pack2.getColony());
        assertTrue(northColony.containsPack(pack2));
    }

    /**
     * Vérifie qu'un déplacement refusé vers la zone d'une autre colonie laisse la meute dans son lieu.
     * La destination est vérifiée avant de quitter l'ancien lieu, pour qu'une erreur ne laisse pas la meute sans lieu.
     */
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

        // pack1 (northColony) ne peut pas aller dans tundraPlace2 (southZone, occupée par southColony)
        assertThrows(IllegalArgumentException.class, () -> pack1.moveToPlace(tundraPlace2));

        // pack1 reste bien dans valleyPlace
        assertSame(valleyPlace, pack1.getPlace());
        assertSame(pack1, valleyPlace.getPack());
    }

    /**
     * Vérifie qu'on ne peut pas retirer une meute de sa colonie tant qu'elle partage une zone avec elle.
     * Sinon la zone aurait une meute sans colonie à côté d'une meute colonisée, et la règle serait cassée.
     */
    @Test
    void testCannotRemovePackFromColonyWhileStillSharingZoneWithColony() {
        northColony.addPack(pack1);
        northColony.addPack(pack2);
        valleyPlace.addPack(pack1);
        ridgePlace.addPack(pack2);

        // Impossible de retirer pack1 de northColony tant qu'elle est encore dans northZone avec pack2
        assertThrows(IllegalStateException.class, () -> northColony.removePack(pack1));

        // Une fois que pack1 a quitté son lieu dans northZone, elle peut quitter northColony
        pack1.leavePlace();
        assertDoesNotThrow(() -> northColony.removePack(pack1));
        assertNull(pack1.getColony());
    }

    /**
     * Vérifie que l'affichage d'une colonie montre tous les loups-garous de toutes ses meutes.
     * La colonie ne garde pas ses loups-garous, elle demande à chaque meute d'afficher les siens.
     */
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
