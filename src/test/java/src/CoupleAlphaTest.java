package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.personnages.creatures.Lycanthrope;
import src.personnages.creatures.lycanthrope.Meute;
import src.personnages.creatures.lycanthrope.Meute.CoupleAlpha;
import src.personnages.creatures.lycanthrope.RangHierarchie;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CoupleAlphaTest {

    private Lycanthrope maleAlpha;
    private Lycanthrope femelleAlpha;

    @BeforeEach
    void setUp() {
        maleAlpha = new Lycanthrope("Fenrir", 'M', 25);
        maleAlpha.setRangDomination(RangHierarchie.ALPHA);

        femelleAlpha = new Lycanthrope("Louve", 'F', 23);
        femelleAlpha.setRangDomination(RangHierarchie.ALPHA);
    }

    @Test
    void testCreationCoupleAlphaValide() {
        CoupleAlpha couple = assertDoesNotThrow(() -> new CoupleAlpha(maleAlpha, femelleAlpha));

        assertNotNull(couple);
        assertSame(maleAlpha, couple.getMaleAlpha());
        assertSame(femelleAlpha, couple.getFemelleAlpha());
    }

    @Test
    void testCreationCoupleAlphaMaleSansRangAlpha() {
        maleAlpha.setRangDomination(RangHierarchie.BETA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CoupleAlpha(maleAlpha, femelleAlpha)
        );
        assertEquals("Le couple alpha ne peut avoir lieu", exception.getMessage());
    }

    @Test
    void testCreationCoupleAlphaMaleRangNull() {
        Lycanthrope maleSansRang = new Lycanthrope("Ragnar", 'M', 20);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CoupleAlpha(maleSansRang, femelleAlpha)
        );
        assertEquals("Le couple alpha ne peut avoir lieu", exception.getMessage());
    }

    @Test
    void testCreationCoupleAlphaMaleMauvaisSexe() {
        Lycanthrope autreFemelle = new Lycanthrope("Freya", 'F', 24);
        autreFemelle.setRangDomination(RangHierarchie.ALPHA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CoupleAlpha(autreFemelle, femelleAlpha)
        );
        assertEquals("Le couple alpha ne peut avoir lieu", exception.getMessage());
    }

    @Test
    void testCreationCoupleAlphaFemelleMauvaisSexe() {
        Lycanthrope autreMale = new Lycanthrope("Bjorn", 'M', 24);
        autreMale.setRangDomination(RangHierarchie.ALPHA);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CoupleAlpha(maleAlpha, autreMale)
        );
        assertEquals("Le couple alpha ne peut avoir lieu", exception.getMessage());
    }

    @Test
    void testGetters() {
        CoupleAlpha couple = new CoupleAlpha(maleAlpha, femelleAlpha);

        assertEquals(maleAlpha, couple.getMaleAlpha());
        assertEquals(femelleAlpha, couple.getFemelleAlpha());
    }

    @Test
    void testToString() {
        CoupleAlpha couple = new CoupleAlpha(maleAlpha, femelleAlpha);
        String expected = "CoupleAlpha{maleAlpha=" + maleAlpha + ", femelleAlpha=" + femelleAlpha + '}';

        assertEquals(expected, couple.toString());
    }

    @Test
    void testNouveauCoupleAlphaParDominationAvecNouvelleFemellePlusForte() {
        maleAlpha.setFacteurImpetuosite(50f);
        femelleAlpha.setFacteurImpetuosite(60f);
        Meute meute = new Meute("MeuteNord", new CoupleAlpha(maleAlpha, femelleAlpha));

        Lycanthrope omegaInit = new Lycanthrope("OmegaInit", 'M', 20);
        Lycanthrope nouveauMale = new Lycanthrope("Ragnar", 'M', 24);
        Lycanthrope nouvelleFemelle = new Lycanthrope("Freya", 'F', 22);

        meute.ajouterLycanthrope(omegaInit);
        meute.ajouterLycanthrope(nouveauMale);
        meute.ajouterLycanthrope(nouvelleFemelle);

        nouveauMale.setRangDomination(RangHierarchie.BETA);
        nouveauMale.setFacteurImpetuosite(90f);

        nouvelleFemelle.setRangDomination(RangHierarchie.GAMMA);
        nouvelleFemelle.setFacteurImpetuosite(85f);

        nouveauMale.tentativeDomination(maleAlpha);

        assertSame(nouveauMale, meute.getCoupleAlpha().getMaleAlpha());
        assertSame(nouvelleFemelle, meute.getCoupleAlpha().getFemelleAlpha());
        assertEquals(RangHierarchie.ALPHA, nouveauMale.getRangDomination());
        assertEquals(RangHierarchie.ALPHA, nouvelleFemelle.getRangDomination());
        assertEquals(RangHierarchie.BETA, maleAlpha.getRangDomination());
        assertEquals(RangHierarchie.BETA, femelleAlpha.getRangDomination());
    }

    @Test
    void testNouveauCoupleAlphaGardeMemeFemelleSiPlusForte() {
        maleAlpha.setFacteurImpetuosite(50f);
        femelleAlpha.setFacteurImpetuosite(95f);
        Meute meute = new Meute("MeuteNord", new CoupleAlpha(maleAlpha, femelleAlpha));

        Lycanthrope omegaInit = new Lycanthrope("OmegaInit", 'M', 20);
        Lycanthrope nouveauMale = new Lycanthrope("Ragnar", 'M', 24);
        Lycanthrope autreFemelle = new Lycanthrope("Freya", 'F', 22);

        meute.ajouterLycanthrope(omegaInit);
        meute.ajouterLycanthrope(nouveauMale);
        meute.ajouterLycanthrope(autreFemelle);

        nouveauMale.setRangDomination(RangHierarchie.BETA);
        nouveauMale.setFacteurImpetuosite(80f);

        autreFemelle.setRangDomination(RangHierarchie.GAMMA);
        autreFemelle.setFacteurImpetuosite(40f);

        nouveauMale.tentativeDomination(maleAlpha);

        assertSame(nouveauMale, meute.getCoupleAlpha().getMaleAlpha());
        assertSame(femelleAlpha, meute.getCoupleAlpha().getFemelleAlpha());
        assertEquals(RangHierarchie.ALPHA, femelleAlpha.getRangDomination());
        assertEquals(RangHierarchie.BETA, maleAlpha.getRangDomination());
        assertEquals(RangHierarchie.GAMMA, autreFemelle.getRangDomination());
    }

    @Test
    void testNouveauCoupleAlphaQuandNouvelleFemelleEtaitOmegaConserveUnOmega() {
        maleAlpha.setFacteurImpetuosite(50f);
        femelleAlpha.setFacteurImpetuosite(40f);
        Meute meute = new Meute("MeuteOmega", new CoupleAlpha(maleAlpha, femelleAlpha));

        Lycanthrope omegaFemelle = new Lycanthrope("OmegaF", 'F', 20);
        meute.ajouterLycanthrope(omegaFemelle);
        omegaFemelle.setFacteurImpetuosite(95f);

        Lycanthrope nouveauMale = new Lycanthrope("Challenger", 'M', 0);
        nouveauMale.setRangDomination(RangHierarchie.BETA);
        nouveauMale.setFacteurImpetuosite(90f);
        meute.ajouterUnBebe(nouveauMale);

        nouveauMale.tentativeDomination(maleAlpha);

        assertSame(nouveauMale, meute.getCoupleAlpha().getMaleAlpha());
        assertSame(omegaFemelle, meute.getCoupleAlpha().getFemelleAlpha());
        assertEquals(RangHierarchie.ALPHA, omegaFemelle.getRangDomination());

        boolean auMoinsUnOmega = meute.getLycanthropeSet().stream()
                .anyMatch(l -> l.getRangDomination() == RangHierarchie.OMEGA);
        assertTrue(auMoinsUnOmega);
    }

    @Test
    void testFemelleNePeutPasDominerMaleAlpha() {
        maleAlpha.setFacteurImpetuosite(50f);
        femelleAlpha.setFacteurImpetuosite(60f);
        Meute meute = new Meute("MeuteNord", new CoupleAlpha(maleAlpha, femelleAlpha));

        Lycanthrope femelleForte = new Lycanthrope("Valkyrie", 'F', 24);
        meute.ajouterLycanthrope(femelleForte);
        femelleForte.setRangDomination(RangHierarchie.BETA);
        femelleForte.setFacteurImpetuosite(99f);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> femelleForte.tentativeDomination(maleAlpha)
        );
        assertEquals("Echec de tentative de domination", exception.getMessage());
        assertSame(maleAlpha, meute.getCoupleAlpha().getMaleAlpha());
    }

    @Test
    void testReproductionSansMeuteLanceException() {
        CoupleAlpha coupleSansMeute = new CoupleAlpha(maleAlpha, femelleAlpha);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                coupleSansMeute::reproduction
        );
        assertEquals("La reproduction ne peut pas avoir lieu", exception.getMessage());
    }

    @Test
    void testReproductionSansBetaDonneRangBetaAuxBebes() {
        Meute meute = new Meute("MeuteSansBeta", new CoupleAlpha(maleAlpha, femelleAlpha));
        Lycanthrope omegaInit = new Lycanthrope("OmegaInit", 'M', 20);
        meute.ajouterLycanthrope(omegaInit);

        Set<Lycanthrope> membresInitiaux = new HashSet<>(meute.getLycanthropeSet());

        meute.getCoupleAlpha().reproduction();

        Set<Lycanthrope> bebes = new HashSet<>(meute.getLycanthropeSet());
        bebes.removeAll(membresInitiaux);

        assertTrue(bebes.size() >= 1 && bebes.size() <= 7);
        for (Lycanthrope bebe : bebes) {
            assertEquals(0, bebe.getAge());
            assertSame(meute, bebe.getMeute());
            assertEquals(RangHierarchie.BETA, bebe.getRangDomination());
        }
    }

    @Test
    void testReproductionAvecBetaExistantDonneRangGammaAuxBebes() {
        Meute meute = new Meute("MeuteAvecBeta", new CoupleAlpha(maleAlpha, femelleAlpha));
        Lycanthrope omegaInit = new Lycanthrope("OmegaInit", 'M', 20);
        Lycanthrope loupBeta = new Lycanthrope("Beta", 'M', 22);

        meute.ajouterLycanthrope(omegaInit);
        meute.ajouterLycanthrope(loupBeta);
        loupBeta.setRangDomination(RangHierarchie.BETA);

        Set<Lycanthrope> membresInitiaux = new HashSet<>(meute.getLycanthropeSet());

        meute.getCoupleAlpha().reproduction();

        Set<Lycanthrope> bebes = new HashSet<>(meute.getLycanthropeSet());
        bebes.removeAll(membresInitiaux);

        assertTrue(bebes.size() >= 1 && bebes.size() <= 7);
        for (Lycanthrope bebe : bebes) {
            assertEquals(0, bebe.getAge());
            assertSame(meute, bebe.getMeute());
            assertEquals(RangHierarchie.GAMMA, bebe.getRangDomination());
        }
    }

    @Test
    void testAjouterUnBebeRefuseAgeNonNul() {
        Meute meute = new Meute("MeuteBebe", new CoupleAlpha(maleAlpha, femelleAlpha));
        Lycanthrope pasBebe = new Lycanthrope("Jeune", 'M', 5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> meute.ajouterUnBebe(pasBebe)
        );
        assertEquals("C'est pas un bebe mais un nain", exception.getMessage());
    }
}
