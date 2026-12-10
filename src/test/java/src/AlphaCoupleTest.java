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

/**
 * Tests du couple alpha d'une meute : un mâle de rang alpha et une femelle, seuls à pouvoir se reproduire.
 * Le couple est une classe imbriquée de {@code Pack}, car il n'a de sens qu'à l'intérieur d'une meute.
 */
class AlphaCoupleTest {

    private Werewolf maleAlpha;
    private Werewolf femaleAlpha;

    /**
     * Crée le mâle alpha et la femelle alpha utilisés par les tests.
     */
    @BeforeEach
    void setUp() {
        maleAlpha = new Werewolf("Fenrir", Sex.MALE, 25);
        maleAlpha.setDominationRank(HierarchyRank.ALPHA);

        femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 23);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
    }

    /**
     * Vérifie qu'un mâle alpha et une femelle forment bien un couple alpha.
     * C'est le cas normal ; le test vérifie que les contrôles du constructeur ne refusent pas un couple correct.
     */
    @Test
    void testValidAlphaCoupleCreation() {
        AlphaCouple couple = assertDoesNotThrow(() -> new AlphaCouple(maleAlpha, femaleAlpha));

        assertNotNull(couple);
        assertSame(maleAlpha, couple.getMaleAlpha());
        assertSame(femaleAlpha, couple.getFemaleAlpha());
    }

    /**
     * Vérifie qu'un mâle qui n'a pas le rang alpha ne peut pas former le couple alpha.
     * Le rang est vérifié dans le constructeur, pour qu'un couple alpha faux ne puisse jamais exister.
     */
    @Test
    void testAlphaCoupleCreationMaleWithoutAlphaRank() {
        maleAlpha.setDominationRank(HierarchyRank.BETA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(maleAlpha, femaleAlpha)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    /**
     * Vérifie qu'un mâle sans rang ne peut pas former le couple alpha.
     * Un rang null est possible (loup-garou solitaire) ; le constructeur doit aussi refuser ce cas.
     */
    @Test
    void testAlphaCoupleCreationMaleWithNullRank() {
        Werewolf maleWithoutRank = new Werewolf("Ragnar", Sex.MALE, 20);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AlphaCouple(maleWithoutRank, femaleAlpha)
        );
        assertEquals("The alpha couple cannot be formed", exception.getMessage());
    }

    /**
     * Vérifie que la place du mâle ne peut pas être prise par une femelle.
     * Le sexe est vérifié dans le constructeur, car le reste du code compte sur un vrai mâle et une vraie femelle.
     */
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

    /**
     * Vérifie que la place de la femelle ne peut pas être prise par un mâle.
     * Même contrôle que pour le mâle, de l'autre côté.
     */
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

    /**
     * Vérifie que le couple rend bien le mâle et la femelle donnés.
     * La meute retrouve ses alphas par ces méthodes ; une inversion casserait la domination et la reproduction.
     */
    @Test
    void testGetters() {
        AlphaCouple couple = new AlphaCouple(maleAlpha, femaleAlpha);

        assertEquals(maleAlpha, couple.getMaleAlpha());
        assertEquals(femaleAlpha, couple.getFemaleAlpha());
    }

    /**
     * Vérifie l'affichage du couple.
     * {@code toString()} réutilise l'affichage de chaque loup-garou, pour ne pas écrire deux fois le même texte.
     */
    @Test
    void testToString() {
        AlphaCouple couple = new AlphaCouple(maleAlpha, femaleAlpha);
        String expected = "AlphaCouple{maleAlpha=" + maleAlpha + ", femaleAlpha=" + femaleAlpha + '}';

        assertEquals(expected, couple.toString());
    }

    /**
     * Vérifie que, quand un mâle domine le mâle alpha et qu'une autre femelle est plus impétueuse,
     * les nouveaux deviennent alpha et les anciens prennent le rang bêta.
     * {@code newAlphaCouple()} choisit la femelle la plus impétueuse et donne à l'ancienne le rang de l'ancien mâle ;
     * le test vérifie les quatre rangs à la fois.
     */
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

    /**
     * Vérifie que la femelle alpha reste en place si c'est toujours la plus impétueuse.
     * Les rangs des femelles ne changent que si la femelle choisie est différente ; le test vérifie ce cas.
     */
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

    /**
     * Vérifie que si la nouvelle femelle alpha était l'oméga, la meute a encore un oméga ensuite.
     * Le nombre d'omégas est gardé dans un compteur ; quand l'oméga devient alpha, le compteur baisse
     * et la meute nomme un nouvel oméga.
     */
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

    /**
     * Vérifie qu'une femelle ne peut pas dominer le mâle alpha.
     * {@code canDominate()} refuse ce cas, sinon une femelle prendrait la place du mâle dans le couple.
     */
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

    /**
     * Vérifie qu'un couple sans meute ne peut pas se reproduire.
     * Les bébés sont ajoutés à la meute du mâle ; sans meute, on lève une exception plutôt que de perdre les bébés.
     */
    @Test
    void testReproductionWithoutPackThrowsException() {
        AlphaCouple coupleWithoutPack = new AlphaCouple(maleAlpha, femaleAlpha);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                coupleWithoutPack::reproduction
        );
        assertEquals("Reproduction cannot take place", exception.getMessage());
    }

    /**
     * Vérifie que le couple ne peut pas se reproduire en dehors de la saison des amours.
     * La saison est gardée dans un booléen, mis à jour par l'événement {@code MatingSeason} ;
     * la reproduction le regarde avant de créer des bébés.
     */
    @Test
    void testReproductionOutsideMatingSeasonThrowsException() {
        Pack pack = new Pack("PackOutsideMatingSeason", new AlphaCouple(maleAlpha, femaleAlpha));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> pack.getAlphaCouple().reproduction()
        );
        assertEquals("Werewolves can only reproduce during the mating season", exception.getMessage());
    }

    /**
     * Vérifie que le couple a entre 1 et 7 bébés de 0 an, qui rejoignent la meute avec le rang bêta s'il n'y a pas de bêta.
     * Le nombre de bébés est tiré au hasard ; le test vérifie donc un intervalle et pas une valeur exacte.
     */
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

    /**
     * Vérifie que les bébés reçoivent le rang gamma quand la meute a déjà un bêta.
     * La présence d'un bêta est vérifiée une fois avant la naissance ; le test vérifie l'autre branche du choix.
     */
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

    /**
     * Vérifie qu'on ne peut pas ajouter comme bébé un loup-garou qui n'a pas 0 an.
     * {@code addABaby()} est à part de {@code addWerewolf()}, car un bébé ne reçoit pas de rang au hasard ;
     * l'âge est vérifié pour qu'on ne s'en serve pas pour un adulte.
     */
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
