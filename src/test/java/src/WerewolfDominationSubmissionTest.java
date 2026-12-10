package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.creatures.werewolfs.HierarchyRank;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de la domination et de la hiérarchie dans une meute.
 * Chaque loup-garou a un rang, une impétuosité et un facteur de domination ; un facteur trop bas le fait descendre d'un rang.
 */
class WerewolfDominationSubmissionTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;
    private AlphaCouple alphaCouple;
    private Pack pack;
    private Werewolf initialOmega;

    /**
     * Crée une meute avec son couple alpha et ses premiers membres.
     */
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

    /**
     * Vérifie que le premier membre qui n'est pas alpha devient oméga, avec une impétuosité sous la moyenne de la meute.
     * {@code passOmega()} donne à l'oméga une impétuosité tirée sous la moyenne des autres, pour qu'il reste le plus faible.
     */
    @Test
    void testFirstNonAlphaMemberBecomesOmegaBelowAverage() {
        assertEquals(HierarchyRank.OMEGA, initialOmega.getDominationRank());
        assertTrue(initialOmega.getFactorImpetuousness() < pack.averageImpetuousness(initialOmega));
        assertTrue(initialOmega.getFactorImpetuousness() < pack.averageImpetuousness());
    }

    /**
     * Vérifie que la moyenne d'impétuosité est impossible quand il ne reste aucun autre membre à compter.
     * On lève une exception au lieu de diviser par 0, ce qui donnerait un résultat faux sans prévenir.
     */
    @Test
    void testAverageImpetuousnessWithoutOtherMemberThrowsException() {
        Werewolf mAlpha = new Werewolf("AlphaM", Sex.MALE, 30);
        mAlpha.setDominationRank(HierarchyRank.ALPHA);
        Werewolf fAlpha = new Werewolf("AlphaF", Sex.FEMALE, 28);
        fAlpha.setDominationRank(HierarchyRank.ALPHA);
        AlphaCouple smallCouple = new AlphaCouple(mAlpha, fAlpha);
        Pack smallPack = new Pack("Small", smallCouple);

        // mAlpha et fAlpha sont déjà là : si on n'en exclut qu'un, l'autre reste.
        assertDoesNotThrow(() -> smallPack.averageImpetuousness(mAlpha));

        // Si on retire fAlpha pour qu'il ne reste qu'un membre, et que ce membre est exclu, cnt == 0.
        smallPack.getWerewolfSet().remove(fAlpha);
        assertThrows(RuntimeException.class, () -> smallPack.averageImpetuousness(mAlpha));
    }

    /**
     * Vérifie qu'une domination réussie échange les rangs quand le dominé avait le meilleur rang.
     * L'échange est fait par {@code tradeBestRank()}, qui compare les rangs avec l'ordre de l'énumération {@code HierarchyRank}.
     */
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

    /**
     * Vérifie que les rangs ne sont pas échangés si le dominant a déjà le meilleur rang.
     * {@code tradeBestRank()} n'échange que si l'autre a un meilleur rang ; le test vérifie l'autre branche.
     */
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

    /**
     * Vérifie qu'on ne peut pas dominer la femelle alpha.
     * {@code canDominate()} regroupe tous les cas interdits, et la tentative lève une exception quand il refuse.
     */
    @Test
    void testDominationAttemptForbiddenOnFemaleAlpha() {
        Werewolf aggressor = new Werewolf("Ragnar", Sex.MALE, 25);
        pack.addWerewolf(aggressor);
        aggressor.setDominationRank(HierarchyRank.BETA);
        aggressor.setFactorImpetuousness(95f);

        assertThrows(IllegalArgumentException.class, () -> aggressor.attemptDomination(femaleAlpha));
    }

    /**
     * Vérifie qu'on ne peut pas dominer un loup-garou plus impétueux.
     * {@code canDominate()} compare les impétuosités ; le test vérifie ce cas interdit.
     */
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

    /**
     * Vérifie qu'un loup-garou sans meute ne provoque pas d'erreur en tentant une domination ou en perdant un rang.
     * Les méthodes vérifient d'abord que la meute n'est pas null et ne font rien sinon, au lieu de planter.
     */
    @Test
    void testLoneWolfDoesNotCrashOnDominationOrRelegation() {
        Werewolf loneWolf = new Werewolf("LoneWolf", Sex.MALE, 24);
        Werewolf other = new Werewolf("Other", Sex.MALE, 24);

        assertDoesNotThrow(() -> loneWolf.attemptDomination(other));
        assertFalse(loneWolf.relegation());
    }

    /**
     * Vérifie qu'un loup-garou perd un rang quand son facteur est trop bas et qu'un autre du même sexe a ce rang.
     * {@code relegation()} passe au rang suivant de l'énumération et remet le facteur à sa valeur de départ.
     */
    @Test
    void testRelegationPossibleIfNotLastOfItsSexAtRank() {
        Werewolf wolf1 = new Werewolf("Wolf1", Sex.MALE, 25);
        Werewolf wolf2 = new Werewolf("Wolf2", Sex.MALE, 26);
        pack.addWerewolf(wolf1);
        pack.addWerewolf(wolf2);

        wolf1.setDominationRank(HierarchyRank.BETA);
        wolf2.setDominationRank(HierarchyRank.BETA);
        wolf1.setDominanceFactor(1f);

        // Un agresseur domine wolf1 -> son facteur tombe à 0 <= RELEGATION_THRESHOLD -> rétrogradation BETA -> GAMMA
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

    /**
     * Vérifie qu'un loup-garou ne perd pas son rang s'il est le dernier de son sexe à l'avoir.
     * La meute vérifie ce cas avec {@code isLastWerewolfRankANDsex()} avant toute rétrogradation.
     */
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

    /**
     * Vérifie que l'arrivée d'un autre mâle au même rang débloque une rétrogradation, qui peut en débloquer une autre.
     * {@code updateRelegations()} recommence tant qu'un loup-garou a été rétrogradé, pour gérer les réactions en chaîne.
     */
    @Test
    void testUnblockingAndCascadeViaUpdateRelegations() {
        Werewolf blockedBetaWolf = new Werewolf("BlockedBeta", Sex.MALE, 25);
        Werewolf blockedGammaWolf = new Werewolf("BlockedGamma", Sex.MALE, 26);
        Werewolf betaUnblocker = new Werewolf("Unblocker", Sex.MALE, 27);

        pack.addWerewolf(blockedBetaWolf);
        pack.addWerewolf(blockedGammaWolf);
        pack.addWerewolf(betaUnblocker);

        // État bloqué au départ : un seul mâle BETA sous le seuil, un seul mâle GAMMA sous le seuil
        blockedBetaWolf.setDominationRank(HierarchyRank.BETA);
        blockedBetaWolf.setDominanceFactor(0f);

        blockedGammaWolf.setDominationRank(HierarchyRank.GAMMA);
        blockedGammaWolf.setDominanceFactor(0f);

        // Un autre mâle atteint le rang BETA : BlockedBeta descend à GAMMA, ce qui débloque BlockedGamma -> DELTA
        betaUnblocker.setDominationRank(HierarchyRank.BETA);

        pack.updateRelegations();

        assertEquals(HierarchyRank.GAMMA, blockedBetaWolf.getDominationRank());
        assertEquals(50f, blockedBetaWolf.getDominanceFactor());

        assertEquals(HierarchyRank.DELTA, blockedGammaWolf.getDominationRank());
        assertEquals(50f, blockedGammaWolf.getDominanceFactor());
    }

    /**
     * Vérifie qu'un loup-garou qui descend au rang oméga a une impétuosité sous la moyenne et un facteur remis à 50,
     * et qu'un oméga ne descend pas plus bas.
     * La descente vers oméga passe par {@code passOmega()}, qui met aussi à jour le nombre d'omégas de la meute.
     */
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
