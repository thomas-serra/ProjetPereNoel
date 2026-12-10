package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Enclosure;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.village.Place;
import src.village.Zone;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des loups-garous solitaires.
 * Un solitaire n'a pas de meute et pas de rang ; quand un mâle et une femelle solitaires se retrouvent dans un lieu sans meute,
 * le lieu forme tout seul une nouvelle meute.
 */
class SolitaryWerewolfTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private Pack originPack;
    private Werewolf omegaFemale;
    private Werewolf betaChallenger;
    private Werewolf regularGamma;
    private Place originPlace;
    private Place emptyClearing;

    /**
     * Crée les lieux, la meute et les loups-garous utilisés par les tests.
     */
    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 30);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);
        maleAlpha.setFactorImpetuousness(90f);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 28);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        femaleAlpha.setFactorImpetuousness(85f);

        originPack = new Pack("OriginPack", new AlphaCouple(maleAlpha, femaleAlpha));

        // Le premier membre ajouté qui n'est pas alpha devient OMEGA tout seul
        omegaFemale = new Werewolf("Selene", Sex.FEMALE, 22);
        originPack.addWerewolf(omegaFemale);

        betaChallenger = new Werewolf("Ragnar", Sex.MALE, 25);
        originPack.addWerewolf(betaChallenger);
        betaChallenger.setDominationRank(HierarchyRank.BETA);
        betaChallenger.setFactorImpetuousness(60f);

        regularGamma = new Werewolf("Bjorn", Sex.MALE, 24);
        originPack.addWerewolf(regularGamma);
        regularGamma.setDominationRank(HierarchyRank.GAMMA);
        regularGamma.setFactorImpetuousness(50f);

        originPlace = new Place("Wolf Den", 2);
        originPlace.addPack(originPack);

        emptyClearing = new Place("Moonlit Clearing", 2);
    }

    /**
     * Vérifie qu'un oméga peut partir, devient solitaire sans rang et peut aller dans un autre lieu.
     * {@code disperse()} retire le loup-garou de sa meute et met son rang à null ; ensuite, {@code setDominationRank()} refuse de lui en redonner un.
     */
    @Test
    void testOmegaWerewolfCanDisperseBecomesSolitaryWithoutRankAndCanMoveElsewhere() {
        assertEquals(HierarchyRank.OMEGA, omegaFemale.getDominationRank());
        assertTrue(omegaFemale.canDisperse());

        omegaFemale.disperse(emptyClearing);

        assertTrue(omegaFemale.isSolitary());
        assertNull(omegaFemale.getPack());
        assertNull(omegaFemale.getDominationRank());
        assertFalse(originPack.getWerewolfSet().contains(omegaFemale));
        assertSame(emptyClearing, omegaFemale.getCurrentPlace());
        assertTrue(emptyClearing.getSolitaryWerewolves().contains(omegaFemale));

        // Les loups-garous solitaires ne peuvent pas avoir de rang
        assertThrows(IllegalStateException.class, () -> omegaFemale.setDominationRank(HierarchyRank.BETA));
    }

    /**
     * Vérifie qu'un mâle qui échoue à devenir alpha peut devenir solitaire tout de suite, selon une probabilité.
     * La probabilité est passée en paramètre, pour tester les deux cas (il part, il reste) sans dépendre du hasard.
     */
    @Test
    void testTryingToBecomeMaleAlphaHasChanceToImmediatelyTurnWerewolfSolitary() {
        double chance = betaChallenger.getSolitaryDispersionChance();

        // Tirage au-dessus de la chance (par exemple 1.0 > 0.3) -> tentative ratée, il reste dans la meute pour l'instant
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha, 1.0d));
        assertFalse(betaChallenger.isSolitary());
        assertSame(originPack, betaChallenger.getPack());
        assertEquals(HierarchyRank.BETA, betaChallenger.getDominationRank());
        assertTrue(betaChallenger.hasAttemptedToBecomeMaleAlpha());

        // Tirage dans la chance (probabilité <= solitaryDispersionChance) -> il devient tout seul solitaire et sans rang !
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha, chance));
        assertTrue(betaChallenger.isSolitary());
        assertNull(betaChallenger.getPack());
        assertNull(betaChallenger.getDominationRank());
        assertFalse(originPack.getWerewolfSet().contains(betaChallenger));
        assertSame(originPlace, betaChallenger.getCurrentPlace());

        // Il peut ensuite aller ailleurs
        betaChallenger.moveToPlace(emptyClearing);
        assertSame(emptyClearing, betaChallenger.getCurrentPlace());
    }

    /**
     * Vérifie qu'un membre ordinaire et les alphas en place ne peuvent pas partir.
     * {@code canDisperse()} regroupe toutes les conditions de départ, et {@code disperse()} la vérifie avant d'agir.
     */
    @Test
    void testRegularWerewolfAndActiveAlphasCannotDisperse() {
        assertFalse(regularGamma.canDisperse());
        assertThrows(IllegalStateException.class, () -> regularGamma.disperse());

        assertFalse(maleAlpha.canDisperse());
        assertThrows(IllegalStateException.class, () -> maleAlpha.disperse());

        assertFalse(femaleAlpha.canDisperse());
        assertThrows(IllegalStateException.class, () -> femaleAlpha.disperse());

        // Un loup-garou encore dans une meute ne peut pas partir seul vers un autre lieu
        assertThrows(IllegalStateException.class, () -> regularGamma.moveToPlace(emptyClearing));
    }

    /**
     * Vérifie qu'un mâle et une femelle solitaires qui se rencontrent dans un lieu sans meute forment une nouvelle meute.
     * La rencontre est gérée par le lieu ({@code addSolitaryWerewolf()}), car c'est lui qui sait qui s'y trouve et s'il a déjà une meute.
     */
    @Test
    void testSolitaryMaleAndFemaleMeetingAtPlaceWithoutPackFormNewPackAndStopBeingSolitary() {
        Zone forestZone = new Zone("Northern Forest");
        Colony colony = new Colony("Northern Colony");
        colony.addPack(originPack);
        forestZone.addPlace(originPlace);
        forestZone.addPlace(emptyClearing);

        // 1. La femelle oméga part vers emptyClearing -> seule là-bas, elle reste solitaire
        assertNull(omegaFemale.disperse(emptyClearing));
        assertTrue(omegaFemale.isSolitary());
        assertNull(omegaFemale.getDominationRank());
        assertFalse(emptyClearing.hasPack());

        // 2. Le mâle bêta échoue à devenir mâle alpha, puis part vers emptyClearing
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha));
        Pack formedPack = betaChallenger.disperse(emptyClearing);

        // Une nouvelle meute est formée à emptyClearing !
        assertNotNull(formedPack);
        assertTrue(emptyClearing.hasPack());
        assertSame(formedPack, emptyClearing.getPack());

        // Aucun des deux n'est plus solitaire, et ils forment le couple ALPHA de la nouvelle meute
        assertFalse(omegaFemale.isSolitary());
        assertFalse(betaChallenger.isSolitary());
        assertSame(formedPack, omegaFemale.getPack());
        assertSame(formedPack, betaChallenger.getPack());
        assertEquals(HierarchyRank.ALPHA, betaChallenger.getDominationRank());
        assertEquals(HierarchyRank.ALPHA, omegaFemale.getDominationRank());
        assertSame(betaChallenger, formedPack.getAlphaCouple().getMaleAlpha());
        assertSame(omegaFemale, formedPack.getAlphaCouple().getFemaleAlpha());
        assertTrue(emptyClearing.getSolitaryWerewolves().isEmpty());

        // Comme emptyClearing est dans forestZone (occupée par Northern Colony), formedPack a rejoint Northern Colony
        assertSame(colony, formedPack.getColony());
    }

    /**
     * Vérifie que deux solitaires dans un lieu qui a déjà une meute n'en forment pas une deuxième, mais le font dans un lieu vide.
     * Le lieu vérifie {@code hasPack()} avant de former une meute, pour garder une seule meute par lieu.
     */
    @Test
    void testSolitaryMaleAndFemaleAtPlaceWithExistingPackDoNotFormSecondPackUntilMovedToEmptyPlace() {
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha));

        // Les deux partent à originPlace, où originPack est DÉJÀ présente !
        omegaFemale.disperse();
        betaChallenger.disperse();

        assertSame(originPlace, omegaFemale.getCurrentPlace());
        assertSame(originPlace, betaChallenger.getCurrentPlace());
        assertSame(originPack, originPlace.getPack());

        // Pas de deuxième meute, car originPlace a déjà une meute -> les deux restent solitaires et sans rang
        assertTrue(omegaFemale.isSolitary());
        assertTrue(betaChallenger.isSolitary());
        assertNull(omegaFemale.getDominationRank());
        assertNull(betaChallenger.getDominationRank());
        assertThrows(IllegalStateException.class, () -> betaChallenger.meet(omegaFemale));

        // Maintenant, les deux vont à emptyClearing (où il n'y a pas de meute) -> ils forment une nouvelle meute !
        assertNull(omegaFemale.moveToPlace(emptyClearing));
        Pack newPack = betaChallenger.moveToPlace(emptyClearing);

        assertNotNull(newPack);
        assertSame(newPack, emptyClearing.getPack());
        assertFalse(omegaFemale.isSolitary());
        assertFalse(betaChallenger.isSolitary());
    }

    /**
     * Vérifie que deux solitaires du même sexe ne forment pas de meute.
     * La nouvelle meute commence par un couple alpha, qui doit être un mâle et une femelle.
     */
    @Test
    void testTwoSolitaryWerewolvesOfSameSexDoNotFormPack() {
        Werewolf loneMale1 = new Werewolf("LoneM1", Sex.MALE, 23);
        Werewolf loneMale2 = new Werewolf("LoneM2", Sex.MALE, 24);

        assertNull(loneMale1.moveToPlace(emptyClearing));
        assertNull(loneMale2.moveToPlace(emptyClearing));

        assertFalse(emptyClearing.hasPack());
        assertTrue(loneMale1.isSolitary());
        assertTrue(loneMale2.isSolitary());
        assertNull(loneMale1.getDominationRank());
        assertNull(loneMale2.getDominationRank());
        assertEquals(2, emptyClearing.getSolitaryWerewolves().size());
    }

    /**
     * Vérifie que deux solitaires qui se rencontrent dans un enclos d'un lieu sans meute forment aussi une meute.
     * Un bâtiment qui accueille un solitaire le signale aussi à son lieu ; la rencontre marche donc aussi dans un bâtiment.
     */
    @Test
    void testSolitaryMaleAndFemaleMeetingInEnclosureInsidePacklessPlaceFormNewPack() {
        Enclosure<Werewolf> enclosure = new Enclosure<>(200f, 6, false, Werewolf.class);
        emptyClearing.addBuilding(enclosure);

        Werewolf loneFemale = new Werewolf("Freya", Sex.FEMALE, 21);
        Werewolf loneMale = new Werewolf("Skoll", Sex.MALE, 23);

        loneFemale.enterBuilding(enclosure);
        assertTrue(loneFemale.isSolitary());
        assertFalse(emptyClearing.hasPack());

        loneMale.enterBuilding(enclosure);

        assertTrue(emptyClearing.hasPack());
        assertFalse(loneFemale.isSolitary());
        assertFalse(loneMale.isSolitary());
        assertSame(emptyClearing.getPack(), loneFemale.getPack());
        assertSame(emptyClearing.getPack(), loneMale.getPack());
    }
}
