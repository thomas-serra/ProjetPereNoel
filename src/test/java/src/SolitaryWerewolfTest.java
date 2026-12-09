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

class SolitaryWerewolfTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private Pack originPack;
    private Werewolf omegaFemale;
    private Werewolf betaChallenger;
    private Werewolf regularGamma;
    private Place originPlace;
    private Place emptyClearing;

    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 30);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);
        maleAlpha.setFactorImpetuousness(90f);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 28);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        femaleAlpha.setFactorImpetuousness(85f);

        originPack = new Pack("OriginPack", new AlphaCouple(maleAlpha, femaleAlpha));

        // First added non-alpha becomes OMEGA automatically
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

        // Solitary werewolves cannot hold a hierarchy rank
        assertThrows(IllegalStateException.class, () -> omegaFemale.setDominationRank(HierarchyRank.BETA));
    }

    @Test
    void testTryingToBecomeMaleAlphaHasChanceToImmediatelyTurnWerewolfSolitary() {
        double chance = betaChallenger.getSolitaryDispersionChance();

        // Roll above chance (e.g. 1.0 > 0.3) -> failed attempt, stays in pack for now
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha, 1.0d));
        assertFalse(betaChallenger.isSolitary());
        assertSame(originPack, betaChallenger.getPack());
        assertEquals(HierarchyRank.BETA, betaChallenger.getDominationRank());
        assertTrue(betaChallenger.hasAttemptedToBecomeMaleAlpha());

        // Roll within chance (probability <= solitaryDispersionChance) -> automatically becomes solitary & rankless!
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha, chance));
        assertTrue(betaChallenger.isSolitary());
        assertNull(betaChallenger.getPack());
        assertNull(betaChallenger.getDominationRank());
        assertFalse(originPack.getWerewolfSet().contains(betaChallenger));
        assertSame(originPlace, betaChallenger.getCurrentPlace());

        // Can then relocate elsewhere
        betaChallenger.moveToPlace(emptyClearing);
        assertSame(emptyClearing, betaChallenger.getCurrentPlace());
    }

    @Test
    void testRegularWerewolfAndActiveAlphasCannotDisperse() {
        assertFalse(regularGamma.canDisperse());
        assertThrows(IllegalStateException.class, () -> regularGamma.disperse());

        assertFalse(maleAlpha.canDisperse());
        assertThrows(IllegalStateException.class, () -> maleAlpha.disperse());

        assertFalse(femaleAlpha.canDisperse());
        assertThrows(IllegalStateException.class, () -> femaleAlpha.disperse());

        // A werewolf still in a pack cannot move independently to another place
        assertThrows(IllegalStateException.class, () -> regularGamma.moveToPlace(emptyClearing));
    }

    @Test
    void testSolitaryMaleAndFemaleMeetingAtPlaceWithoutPackFormNewPackAndStopBeingSolitary() {
        Zone forestZone = new Zone("Northern Forest");
        Colony colony = new Colony("Northern Colony");
        colony.addPack(originPack);
        forestZone.addPlace(originPlace);
        forestZone.addPlace(emptyClearing);

        // 1. Omega female disperses to emptyClearing -> alone there, remains solitary
        assertNull(omegaFemale.disperse(emptyClearing));
        assertTrue(omegaFemale.isSolitary());
        assertNull(omegaFemale.getDominationRank());
        assertFalse(emptyClearing.hasPack());

        // 2. Beta male fails to become alpha male, then disperses to emptyClearing
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha));
        Pack formedPack = betaChallenger.disperse(emptyClearing);

        // A new pack is formed at emptyClearing!
        assertNotNull(formedPack);
        assertTrue(emptyClearing.hasPack());
        assertSame(formedPack, emptyClearing.getPack());

        // Neither is solitary anymore, and both are the ALPHA couple of the new pack
        assertFalse(omegaFemale.isSolitary());
        assertFalse(betaChallenger.isSolitary());
        assertSame(formedPack, omegaFemale.getPack());
        assertSame(formedPack, betaChallenger.getPack());
        assertEquals(HierarchyRank.ALPHA, betaChallenger.getDominationRank());
        assertEquals(HierarchyRank.ALPHA, omegaFemale.getDominationRank());
        assertSame(betaChallenger, formedPack.getAlphaCouple().getMaleAlpha());
        assertSame(omegaFemale, formedPack.getAlphaCouple().getFemaleAlpha());
        assertTrue(emptyClearing.getSolitaryWerewolves().isEmpty());

        // Because emptyClearing is in forestZone (occupied by Northern Colony), formedPack joined Northern Colony
        assertSame(colony, formedPack.getColony());
    }

    @Test
    void testSolitaryMaleAndFemaleAtPlaceWithExistingPackDoNotFormSecondPackUntilMovedToEmptyPlace() {
        assertThrows(IllegalArgumentException.class, () -> betaChallenger.attemptDomination(maleAlpha));

        // Both disperse at originPlace, where originPack is ALREADY present!
        omegaFemale.disperse();
        betaChallenger.disperse();

        assertSame(originPlace, omegaFemale.getCurrentPlace());
        assertSame(originPlace, betaChallenger.getCurrentPlace());
        assertSame(originPack, originPlace.getPack());

        // No second pack formed because originPlace already has a pack -> both remain solitary & rankless
        assertTrue(omegaFemale.isSolitary());
        assertTrue(betaChallenger.isSolitary());
        assertNull(omegaFemale.getDominationRank());
        assertNull(betaChallenger.getDominationRank());
        assertThrows(IllegalStateException.class, () -> betaChallenger.meet(omegaFemale));

        // Now both relocate to emptyClearing (where there is no pack) -> they form a new pack!
        assertNull(omegaFemale.moveToPlace(emptyClearing));
        Pack newPack = betaChallenger.moveToPlace(emptyClearing);

        assertNotNull(newPack);
        assertSame(newPack, emptyClearing.getPack());
        assertFalse(omegaFemale.isSolitary());
        assertFalse(betaChallenger.isSolitary());
    }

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
