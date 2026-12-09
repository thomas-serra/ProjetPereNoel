package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.creatures.werewolfs.HierarchyRank;

import static org.junit.jupiter.api.Assertions.*;

class WerewolfDominationSubmissionTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private AlphaCouple alphaCouple;
    private Pack pack;
    private Werewolf initialOmega;

    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 30);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);
        maleAlpha.setFactorImpetuousness(90f);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 28);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        femaleAlpha.setFactorImpetuousness(80f);

        alphaCouple = new AlphaCouple(maleAlpha, femaleAlpha);
        pack = new Pack("NorthPack", alphaCouple);

        initialOmega = new Werewolf("InitialOmega", Sex.FEMALE, 25);
        pack.addWerewolf(initialOmega);
    }

    @Test
    void testFirstNonAlphaMemberBecomesOmegaBelowAverage() {
        assertEquals(HierarchyRank.OMEGA, initialOmega.getDominationRank());
        assertTrue(initialOmega.getFactorImpetuousness() < pack.averageImpetuousness(initialOmega));
        assertTrue(initialOmega.getFactorImpetuousness() < pack.averageImpetuousness());
    }

    @Test
    void testAverageImpetuousnessWithoutOtherMemberThrowsException() {
        Werewolf mAlpha = new Werewolf("AlphaM", Sex.MALE, 30);
        mAlpha.setDominationRank(HierarchyRank.ALPHA);
        Werewolf fAlpha = new Werewolf("AlphaF", Sex.FEMALE, 28);
        fAlpha.setDominationRank(HierarchyRank.ALPHA);
        AlphaCouple smallCouple = new AlphaCouple(mAlpha, fAlpha);
        Pack smallPack = new Pack("Small", smallCouple);

        // mAlpha and fAlpha are already there: excluding only one of them, the other one remains.
        assertDoesNotThrow(() -> smallPack.averageImpetuousness(mAlpha));

        // If fAlpha is removed so that only one member is left and that member is excluded, cnt == 0.
        smallPack.getWerewolfSet().remove(fAlpha);
        assertThrows(RuntimeException.class, () -> smallPack.averageImpetuousness(mAlpha));
    }

    @Test
    void testSuccessfulDominationAttemptSwapsBestRank() {
        Werewolf aggressor = new Werewolf("Ragnar", Sex.MALE, 25);
        Werewolf target = new Werewolf("Bjorn", Sex.MALE, 26);

        pack.addWerewolf(aggressor);
        pack.addWerewolf(target);

        aggressor.setDominationRank(HierarchyRank.GAMMA);
        aggressor.setFactorImpetuousness(60f);
        float aggressorDominanceBefore = aggressor.getDominanceFactor();

        target.setDominationRank(HierarchyRank.BETA);
        target.setFactorImpetuousness(50f);
        float targetDominanceBefore = target.getDominanceFactor();

        aggressor.attemptDomination(target);

        assertEquals(HierarchyRank.BETA, aggressor.getDominationRank());
        assertEquals(HierarchyRank.GAMMA, target.getDominationRank());
        assertEquals(aggressorDominanceBefore + 1f, aggressor.getDominanceFactor());
        assertEquals(targetDominanceBefore - 1f, target.getDominanceFactor());
    }

    @Test
    void testDominationAttemptWithoutSwapIfAggressorAlreadyHasBetterRank() {
        Werewolf aggressor = new Werewolf("Ragnar", Sex.MALE, 25);
        Werewolf target = new Werewolf("Bjorn", Sex.MALE, 26);

        pack.addWerewolf(aggressor);
        pack.addWerewolf(target);

        aggressor.setDominationRank(HierarchyRank.BETA);
        aggressor.setFactorImpetuousness(60f);

        target.setDominationRank(HierarchyRank.DELTA);
        target.setFactorImpetuousness(40f);

        aggressor.attemptDomination(target);

        assertEquals(HierarchyRank.BETA, aggressor.getDominationRank());
        assertEquals(HierarchyRank.DELTA, target.getDominationRank());
    }

    @Test
    void testDominationAttemptForbiddenOnFemaleAlpha() {
        Werewolf aggressor = new Werewolf("Ragnar", Sex.MALE, 25);
        pack.addWerewolf(aggressor);
        aggressor.setDominationRank(HierarchyRank.BETA);
        aggressor.setFactorImpetuousness(95f);

        assertThrows(IllegalArgumentException.class, () -> aggressor.attemptDomination(femaleAlpha));
    }

    @Test
    void testDominationAttemptForbiddenIfTargetIsStronger() {
        Werewolf aggressor = new Werewolf("Ragnar", Sex.MALE, 25);
        Werewolf target = new Werewolf("Bjorn", Sex.MALE, 26);
        pack.addWerewolf(aggressor);
        pack.addWerewolf(target);

        aggressor.setDominationRank(HierarchyRank.GAMMA);
        aggressor.setFactorImpetuousness(30f);
        target.setDominationRank(HierarchyRank.BETA);
        target.setFactorImpetuousness(70f);

        assertThrows(IllegalArgumentException.class, () -> aggressor.attemptDomination(target));
    }

    @Test
    void testLoneWolfDoesNotCrashOnDominationOrRelegation() {
        Werewolf loneWolf = new Werewolf("LoneWolf", Sex.MALE, 24);
        Werewolf other = new Werewolf("Other", Sex.MALE, 24);

        assertDoesNotThrow(() -> loneWolf.attemptDomination(other));
        assertFalse(loneWolf.relegation());
    }

    @Test
    void testRelegationPossibleIfNotLastOfItsSexAtRank() {
        Werewolf wolf1 = new Werewolf("Wolf1", Sex.MALE, 25);
        Werewolf wolf2 = new Werewolf("Wolf2", Sex.MALE, 26);
        pack.addWerewolf(wolf1);
        pack.addWerewolf(wolf2);

        wolf1.setDominationRank(HierarchyRank.BETA);
        wolf2.setDominationRank(HierarchyRank.BETA);
        wolf1.setDominanceFactor(1f);

        // An aggressor dominates wolf1 -> its factor drops to 0 <= RELEGATION_THRESHOLD -> relegation BETA -> GAMMA
        Werewolf aggressor = new Werewolf("Aggressor", Sex.MALE, 27);
        pack.addWerewolf(aggressor);
        aggressor.setDominationRank(HierarchyRank.BETA);
        aggressor.setFactorImpetuousness(70f);
        wolf1.setFactorImpetuousness(40f);

        aggressor.attemptDomination(wolf1);

        assertEquals(HierarchyRank.GAMMA, wolf1.getDominationRank());
        assertEquals(50f, wolf1.getDominanceFactor());
        assertFalse(wolf1.isBelowRelegationThreshold());
    }

    @Test
    void testRelegationBlockedIfLastOfItsSexAtRank() {
        Werewolf onlyBetaWolf = new Werewolf("OnlyBeta", Sex.MALE, 25);
        Werewolf aggressor = new Werewolf("Aggressor", Sex.MALE, 27);
        pack.addWerewolf(onlyBetaWolf);
        pack.addWerewolf(aggressor);

        onlyBetaWolf.setDominationRank(HierarchyRank.BETA);
        onlyBetaWolf.setDominanceFactor(1f);
        onlyBetaWolf.setFactorImpetuousness(40f);

        aggressor.setDominationRank(HierarchyRank.ALPHA);
        aggressor.setFactorImpetuousness(75f);

        aggressor.attemptDomination(onlyBetaWolf);

        assertEquals(HierarchyRank.BETA, onlyBetaWolf.getDominationRank());
        assertTrue(onlyBetaWolf.isBelowRelegationThreshold());
        assertEquals(0f, onlyBetaWolf.getDominanceFactor());
    }

    @Test
    void testUnblockingAndCascadeViaUpdateRelegations() {
        Werewolf blockedBetaWolf = new Werewolf("BlockedBeta", Sex.MALE, 25);
        Werewolf blockedGammaWolf = new Werewolf("BlockedGamma", Sex.MALE, 26);
        Werewolf betaUnblocker = new Werewolf("Unblocker", Sex.MALE, 27);

        pack.addWerewolf(blockedBetaWolf);
        pack.addWerewolf(blockedGammaWolf);
        pack.addWerewolf(betaUnblocker);

        // Initial blocked state: only 1 BETA male below the threshold, only 1 GAMMA male below the threshold
        blockedBetaWolf.setDominationRank(HierarchyRank.BETA);
        blockedBetaWolf.setDominanceFactor(0f);

        blockedGammaWolf.setDominationRank(HierarchyRank.GAMMA);
        blockedGammaWolf.setDominanceFactor(0f);

        // Another male reaches the BETA rank: BlockedBeta drops to GAMMA, which unblocks BlockedGamma -> DELTA
        betaUnblocker.setDominationRank(HierarchyRank.BETA);

        pack.updateRelegations();

        assertEquals(HierarchyRank.GAMMA, blockedBetaWolf.getDominationRank());
        assertEquals(50f, blockedBetaWolf.getDominanceFactor());

        assertEquals(HierarchyRank.DELTA, blockedGammaWolf.getDominationRank());
        assertEquals(50f, blockedGammaWolf.getDominanceFactor());
    }

    @Test
    void testRelegationToOmegaUpdatesImpetuousnessAndResetsDominanceFactor() {
        Werewolf psiWolf1 = new Werewolf("Psi1", Sex.MALE, 25);
        Werewolf psiWolf2 = new Werewolf("Psi2", Sex.MALE, 26);
        pack.addWerewolf(psiWolf1);
        pack.addWerewolf(psiWolf2);

        psiWolf1.setDominationRank(HierarchyRank.PSI);
        psiWolf2.setDominationRank(HierarchyRank.PSI);
        psiWolf1.setDominanceFactor(0f);

        assertTrue(psiWolf1.relegation());

        assertEquals(HierarchyRank.OMEGA, psiWolf1.getDominationRank());
        assertEquals(50f, psiWolf1.getDominanceFactor());
        assertTrue(psiWolf1.getFactorImpetuousness() < pack.averageImpetuousness(psiWolf1));
        assertFalse(psiWolf1.relegation());
    }
}
