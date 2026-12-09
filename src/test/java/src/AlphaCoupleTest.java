package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.creatures.werewolfs.HierarchyRank;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AlphaCoupleTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;

    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 25);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 23);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
    }

    @Test
    void testValidAlphaCoupleCreation() {
        AlphaCouple couple = assertDoesNotThrow(() -> new AlphaCouple(maleAlpha, femaleAlpha));

        assertNotNull(couple);
        assertSame(maleAlpha, couple.getMaleAlpha());
        assertSame(femaleAlpha, couple.getFemaleAlpha());
    }

    @Test
    void testAlphaCoupleCreationMaleWithoutAlphaRank() {
        maleAlpha.setDominationRank(HierarchyRank.BETA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(maleAlpha, femaleAlpha)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    @Test
    void testAlphaCoupleCreationMaleWithNullRank() {
        Werewolf maleWithoutRank = new Werewolf("Ragnar", Sex.MALE, 20);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(maleWithoutRank, femaleAlpha)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    @Test
    void testAlphaCoupleCreationMaleWrongSex() {
        Werewolf otherFemale = new Werewolf("Freya", Sex.FEMALE, 24);
        otherFemale.setDominationRank(HierarchyRank.ALPHA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(otherFemale, femaleAlpha)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    @Test
    void testAlphaCoupleCreationFemaleWrongSex() {
        Werewolf otherMale = new Werewolf("Bjorn", Sex.MALE, 24);
        otherMale.setDominationRank(HierarchyRank.ALPHA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(maleAlpha, otherMale)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    @Test
    void testGetters() {
        AlphaCouple couple = new AlphaCouple(maleAlpha, femaleAlpha);

        assertEquals(maleAlpha, couple.getMaleAlpha());
        assertEquals(femaleAlpha, couple.getFemaleAlpha());
    }

    @Test
    void testToString() {
        AlphaCouple couple = new AlphaCouple(maleAlpha, femaleAlpha);
        String expected = "AlphaCouple{maleAlpha=" + maleAlpha + ", femaleAlpha=" + femaleAlpha + '}';

        assertEquals(expected, couple.toString());
    }

    @Test
    void testNewAlphaCoupleByDominationWithStrongerNewFemale() {
        maleAlpha.setFactorImpetuousness(50f);
        femaleAlpha.setFactorImpetuousness(60f);
        Pack pack = new Pack("NorthPack", new AlphaCouple(maleAlpha, femaleAlpha));

        Werewolf initialOmega = new Werewolf("InitialOmega", Sex.MALE, 20);
        Werewolf newMale = new Werewolf("Ragnar", Sex.MALE, 24);
        Werewolf newFemale = new Werewolf("Freya", Sex.FEMALE, 22);

        pack.addWerewolf(initialOmega);
        pack.addWerewolf(newMale);
        pack.addWerewolf(newFemale);

        newMale.setDominationRank(HierarchyRank.BETA);
        newMale.setFactorImpetuousness(90f);

        newFemale.setDominationRank(HierarchyRank.GAMMA);
        newFemale.setFactorImpetuousness(85f);

        newMale.attemptDomination(maleAlpha);

        assertSame(newMale, pack.getAlphaCouple().getMaleAlpha());
        assertSame(newFemale, pack.getAlphaCouple().getFemaleAlpha());
        assertEquals(HierarchyRank.ALPHA, newMale.getDominationRank());
        assertEquals(HierarchyRank.ALPHA, newFemale.getDominationRank());
        assertEquals(HierarchyRank.BETA, maleAlpha.getDominationRank());
        assertEquals(HierarchyRank.BETA, femaleAlpha.getDominationRank());
    }

    @Test
    void testNewAlphaCoupleKeepsSameFemaleIfStronger() {
        maleAlpha.setFactorImpetuousness(50f);
        femaleAlpha.setFactorImpetuousness(95f);
        Pack pack = new Pack("NorthPack", new AlphaCouple(maleAlpha, femaleAlpha));

        Werewolf initialOmega = new Werewolf("InitialOmega", Sex.MALE, 20);
        Werewolf newMale = new Werewolf("Ragnar", Sex.MALE, 24);
        Werewolf otherFemale = new Werewolf("Freya", Sex.FEMALE, 22);

        pack.addWerewolf(initialOmega);
        pack.addWerewolf(newMale);
        pack.addWerewolf(otherFemale);

        newMale.setDominationRank(HierarchyRank.BETA);
        newMale.setFactorImpetuousness(80f);

        otherFemale.setDominationRank(HierarchyRank.GAMMA);
        otherFemale.setFactorImpetuousness(40f);

        newMale.attemptDomination(maleAlpha);

        assertSame(newMale, pack.getAlphaCouple().getMaleAlpha());
        assertSame(femaleAlpha, pack.getAlphaCouple().getFemaleAlpha());
        assertEquals(HierarchyRank.ALPHA, femaleAlpha.getDominationRank());
        assertEquals(HierarchyRank.BETA, maleAlpha.getDominationRank());
        assertEquals(HierarchyRank.GAMMA, otherFemale.getDominationRank());
    }

    @Test
    void testNewAlphaCoupleWhenNewFemaleWasOmegaKeepsAnOmega() {
        maleAlpha.setFactorImpetuousness(50f);
        femaleAlpha.setFactorImpetuousness(40f);
        Pack pack = new Pack("OmegaPack", new AlphaCouple(maleAlpha, femaleAlpha));

        Werewolf omegaFemale = new Werewolf("OmegaF", Sex.FEMALE, 20);
        pack.addWerewolf(omegaFemale);
        omegaFemale.setFactorImpetuousness(95f);

        Werewolf newMale = new Werewolf("Challenger", Sex.MALE, 0);
        newMale.setDominationRank(HierarchyRank.BETA);
        newMale.setFactorImpetuousness(90f);
        pack.addABaby(newMale);

        newMale.attemptDomination(maleAlpha);

        assertSame(newMale, pack.getAlphaCouple().getMaleAlpha());
        assertSame(omegaFemale, pack.getAlphaCouple().getFemaleAlpha());
        assertEquals(HierarchyRank.ALPHA, omegaFemale.getDominationRank());

        boolean atLeastOneOmega = pack.getWerewolfSet().stream()
                .anyMatch(w -> w.getDominationRank() == HierarchyRank.OMEGA);
        assertTrue(atLeastOneOmega);
    }

    @Test
    void testFemaleCannotDominateMaleAlpha() {
        maleAlpha.setFactorImpetuousness(50f);
        femaleAlpha.setFactorImpetuousness(60f);
        Pack pack = new Pack("NorthPack", new AlphaCouple(maleAlpha, femaleAlpha));

        Werewolf strongFemale = new Werewolf("Valkyrie", Sex.FEMALE, 24);
        pack.addWerewolf(strongFemale);
        strongFemale.setDominationRank(HierarchyRank.BETA);
        strongFemale.setFactorImpetuousness(99f);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> strongFemale.attemptDomination(maleAlpha)
        );
        assertEquals("Domination attempt failed", exception.getMessage());
        assertSame(maleAlpha, pack.getAlphaCouple().getMaleAlpha());
    }

    @Test
    void testReproductionWithoutPackThrowsException() {
        AlphaCouple coupleWithoutPack = new AlphaCouple(maleAlpha, femaleAlpha);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                coupleWithoutPack::reproduction
        );
        assertEquals("Reproduction cannot take place", exception.getMessage());
    }

    @Test
    void testReproductionOutsideMatingSeasonThrowsException() {
        Pack pack = new Pack("PackOutsideMatingSeason", new AlphaCouple(maleAlpha, femaleAlpha));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> pack.getAlphaCouple().reproduction()
        );
        assertEquals("Werewolves can only reproduce during the mating season", exception.getMessage());
    }

    @Test
    void testReproductionWithoutBetaGivesBetaRankToBabies() {
        Pack pack = new Pack("PackWithoutBeta", new AlphaCouple(maleAlpha, femaleAlpha));
        Werewolf initialOmega = new Werewolf("InitialOmega", Sex.MALE, 20);
        pack.addWerewolf(initialOmega);
        pack.startMatingSeason();

        Set<Werewolf> initialMembers = new HashSet<>(pack.getWerewolfSet());

        pack.getAlphaCouple().reproduction();

        Set<Werewolf> babies = new HashSet<>(pack.getWerewolfSet());
        babies.removeAll(initialMembers);

        assertTrue(babies.size() >= 1 && babies.size() <= 7);
        for (Werewolf baby : babies) {
            assertEquals(0, baby.getAge());
            assertSame(pack, baby.getPack());
            assertEquals(HierarchyRank.BETA, baby.getDominationRank());
        }
    }

    @Test
    void testReproductionWithExistingBetaGivesGammaRankToBabies() {
        Pack pack = new Pack("PackWithBeta", new AlphaCouple(maleAlpha, femaleAlpha));
        Werewolf initialOmega = new Werewolf("InitialOmega", Sex.MALE, 20);
        Werewolf betaWolf = new Werewolf("Beta", Sex.MALE, 22);

        pack.addWerewolf(initialOmega);
        pack.addWerewolf(betaWolf);
        betaWolf.setDominationRank(HierarchyRank.BETA);
        pack.startMatingSeason();

        Set<Werewolf> initialMembers = new HashSet<>(pack.getWerewolfSet());

        pack.getAlphaCouple().reproduction();

        Set<Werewolf> babies = new HashSet<>(pack.getWerewolfSet());
        babies.removeAll(initialMembers);

        assertTrue(babies.size() >= 1 && babies.size() <= 7);
        for (Werewolf baby : babies) {
            assertEquals(0, baby.getAge());
            assertSame(pack, baby.getPack());
            assertEquals(HierarchyRank.GAMMA, baby.getDominationRank());
        }
    }

    @Test
    void testAddABabyRejectsNonZeroAge() {
        Pack pack = new Pack("BabyPack", new AlphaCouple(maleAlpha, femaleAlpha));
        Werewolf notABaby = new Werewolf("Young", Sex.MALE, 5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> pack.addABaby(notABaby)
        );
        assertEquals("This is not a baby", exception.getMessage());
    }
}
