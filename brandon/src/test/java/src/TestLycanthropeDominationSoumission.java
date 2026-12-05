package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.personnages.creatures.Lycanthrope;
import src.personnages.creatures.lycanthrope.Meute;
import src.personnages.creatures.lycanthrope.Meute.CoupleAlpha;
import src.personnages.creatures.lycanthrope.RangHierarchie;

import static org.junit.jupiter.api.Assertions.*;

class TestLycanthropeDominationSoumission {

    private Lycanthrope maleAlpha;
    private Lycanthrope femelleAlpha;
    private CoupleAlpha coupleAlpha;
    private Meute meute;
    private Lycanthrope omegaInitial;

    @BeforeEach
    void setUp() {
        maleAlpha = new Lycanthrope("Fenrir", 'M', 30);
        maleAlpha.setRangDomination(RangHierarchie.ALPHA);
        maleAlpha.setFacteurImpetuosite(90f);

        femelleAlpha = new Lycanthrope("Louve", 'F', 28);
        femelleAlpha.setRangDomination(RangHierarchie.ALPHA);
        femelleAlpha.setFacteurImpetuosite(80f);

        coupleAlpha = new CoupleAlpha(maleAlpha, femelleAlpha);
        meute = new Meute("MeuteNord", coupleAlpha);

        omegaInitial = new Lycanthrope("OmegaInit", 'F', 25);
        meute.ajouterLycanthrope(omegaInitial);
    }

    @Test
    void testPremierMembreNonAlphaDevientOmegaSousLaMoyenne() {
        assertEquals(RangHierarchie.OMEGA, omegaInitial.getRangDomination());
        assertTrue(omegaInitial.getFacteurImpetuosite() < meute.moyenneImpetuosite(omegaInitial));
        assertTrue(omegaInitial.getFacteurImpetuosite() < meute.moyenneImpetuosite());
    }

    @Test
    void testMoyenneImpetuositeSansAutreMembreLanceException() {
        Lycanthrope mAlpha = new Lycanthrope("AlphaM", 'M', 30);
        mAlpha.setRangDomination(RangHierarchie.ALPHA);
        Lycanthrope fAlpha = new Lycanthrope("AlphaF", 'F', 28);
        fAlpha.setRangDomination(RangHierarchie.ALPHA);
        CoupleAlpha petitCouple = new CoupleAlpha(mAlpha, fAlpha);
        Meute petiteMeute = new Meute("Petite", petitCouple);

        // Il y a deja mAlpha et fAlpha : en excluant un seul des deux, il reste l'autre.
        assertDoesNotThrow(() -> petiteMeute.moyenneImpetuosite(mAlpha));

        // Si on retire fAlpha pour ne laisser qu'un seul membre et qu'on l'exclut, cpt == 0.
        petiteMeute.getLycanthropeSet().remove(fAlpha);
        assertThrows(RuntimeException.class, () -> petiteMeute.moyenneImpetuosite(mAlpha));
    }

    @Test
    void testTentativeDominationReussieEchangeMeilleurRang() {
        Lycanthrope agresseur = new Lycanthrope("Ragnar", 'M', 25);
        Lycanthrope cible = new Lycanthrope("Bjorn", 'M', 26);

        meute.ajouterLycanthrope(agresseur);
        meute.ajouterLycanthrope(cible);

        agresseur.setRangDomination(RangHierarchie.GAMMA);
        agresseur.setFacteurImpetuosite(60f);
        float domAgresseurAvant = agresseur.getFacteurDomination();

        cible.setRangDomination(RangHierarchie.BETA);
        cible.setFacteurImpetuosite(50f);
        float domCibleAvant = cible.getFacteurDomination();

        agresseur.tentativeDomination(cible);

        assertEquals(RangHierarchie.BETA, agresseur.getRangDomination());
        assertEquals(RangHierarchie.GAMMA, cible.getRangDomination());
        assertEquals(domAgresseurAvant + 1f, agresseur.getFacteurDomination());
        assertEquals(domCibleAvant - 1f, cible.getFacteurDomination());
    }

    @Test
    void testTentativeDominationSansEchangeSiAgresseurDejaMeilleurRang() {
        Lycanthrope agresseur = new Lycanthrope("Ragnar", 'M', 25);
        Lycanthrope cible = new Lycanthrope("Bjorn", 'M', 26);

        meute.ajouterLycanthrope(agresseur);
        meute.ajouterLycanthrope(cible);

        agresseur.setRangDomination(RangHierarchie.BETA);
        agresseur.setFacteurImpetuosite(60f);

        cible.setRangDomination(RangHierarchie.DELTA);
        cible.setFacteurImpetuosite(40f);

        agresseur.tentativeDomination(cible);

        assertEquals(RangHierarchie.BETA, agresseur.getRangDomination());
        assertEquals(RangHierarchie.DELTA, cible.getRangDomination());
    }

    @Test
    void testTentativeDominationInterditeSurFemelleAlpha() {
        Lycanthrope agresseur = new Lycanthrope("Ragnar", 'M', 25);
        meute.ajouterLycanthrope(agresseur);
        agresseur.setRangDomination(RangHierarchie.BETA);
        agresseur.setFacteurImpetuosite(95f);

        assertThrows(IllegalArgumentException.class, () -> agresseur.tentativeDomination(femelleAlpha));
    }

    @Test
    void testTentativeDominationInterditeSiCiblePlusForte() {
        Lycanthrope agresseur = new Lycanthrope("Ragnar", 'M', 25);
        Lycanthrope cible = new Lycanthrope("Bjorn", 'M', 26);
        meute.ajouterLycanthrope(agresseur);
        meute.ajouterLycanthrope(cible);

        agresseur.setRangDomination(RangHierarchie.GAMMA);
        agresseur.setFacteurImpetuosite(30f);
        cible.setRangDomination(RangHierarchie.BETA);
        cible.setFacteurImpetuosite(70f);

        assertThrows(IllegalArgumentException.class, () -> agresseur.tentativeDomination(cible));
    }

    @Test
    void testLoupSolitaireNePlantePasSurDominationNiRelegation() {
        Lycanthrope solitaire = new Lycanthrope("LoupSolitaire", 'M', 24);
        Lycanthrope autre = new Lycanthrope("Autre", 'M', 24);

        assertDoesNotThrow(() -> solitaire.tentativeDomination(autre));
        assertFalse(solitaire.relegation());
    }

    @Test
    void testRelegationPossibleSiPasDernierDeSonSexeAuRang() {
        Lycanthrope loup1 = new Lycanthrope("Loup1", 'M', 25);
        Lycanthrope loup2 = new Lycanthrope("Loup2", 'M', 26);
        meute.ajouterLycanthrope(loup1);
        meute.ajouterLycanthrope(loup2);

        loup1.setRangDomination(RangHierarchie.BETA);
        loup2.setRangDomination(RangHierarchie.BETA);
        loup1.setFacteurDomination(1f);

        // Un agresseur domine loup1 -> son facteur baisse a 0 <= SEUIL_RELEGATION -> relegation BETA -> GAMMA
        Lycanthrope agresseur = new Lycanthrope("Agresseur", 'M', 27);
        meute.ajouterLycanthrope(agresseur);
        agresseur.setRangDomination(RangHierarchie.BETA);
        agresseur.setFacteurImpetuosite(70f);
        loup1.setFacteurImpetuosite(40f);

        agresseur.tentativeDomination(loup1);

        assertEquals(RangHierarchie.GAMMA, loup1.getRangDomination());
        assertEquals(50f, loup1.getFacteurDomination());
        assertFalse(loup1.estSousSeuilReleguation());
    }

    @Test
    void testRelegationBloqueeSiDernierDeSonSexeAuRang() {
        Lycanthrope loupSeulBeta = new Lycanthrope("LoupSeul", 'M', 25);
        Lycanthrope agresseur = new Lycanthrope("Agresseur", 'M', 27);
        meute.ajouterLycanthrope(loupSeulBeta);
        meute.ajouterLycanthrope(agresseur);

        loupSeulBeta.setRangDomination(RangHierarchie.BETA);
        loupSeulBeta.setFacteurDomination(1f);
        loupSeulBeta.setFacteurImpetuosite(40f);

        agresseur.setRangDomination(RangHierarchie.ALPHA);
        agresseur.setFacteurImpetuosite(75f);

        agresseur.tentativeDomination(loupSeulBeta);

        assertEquals(RangHierarchie.BETA, loupSeulBeta.getRangDomination());
        assertTrue(loupSeulBeta.estSousSeuilReleguation());
        assertEquals(0f, loupSeulBeta.getFacteurDomination());
    }

    @Test
    void testDeblocageEtCascadeViaUpdateRelegations() {
        Lycanthrope loupBetaBloque = new Lycanthrope("BetaBloque", 'M', 25);
        Lycanthrope loupGammaBloque = new Lycanthrope("GammaBloque", 'M', 26);
        Lycanthrope debloqueurBeta = new Lycanthrope("Debloqueur", 'M', 27);

        meute.ajouterLycanthrope(loupBetaBloque);
        meute.ajouterLycanthrope(loupGammaBloque);
        meute.ajouterLycanthrope(debloqueurBeta);

        // Etat bloque initial : 1 seul male BETA sous le seuil, 1 seul male GAMMA sous le seuil
        loupBetaBloque.setRangDomination(RangHierarchie.BETA);
        loupBetaBloque.setFacteurDomination(0f);

        loupGammaBloque.setRangDomination(RangHierarchie.GAMMA);
        loupGammaBloque.setFacteurDomination(0f);

        // Un autre male passe au rang BETA : BetaBloque descend en GAMMA, ce qui debloque GammaBloque -> DELTA
        debloqueurBeta.setRangDomination(RangHierarchie.BETA);

        meute.updateRelegations();

        assertEquals(RangHierarchie.GAMMA, loupBetaBloque.getRangDomination());
        assertEquals(50f, loupBetaBloque.getFacteurDomination());

        assertEquals(RangHierarchie.DELTA, loupGammaBloque.getRangDomination());
        assertEquals(50f, loupGammaBloque.getFacteurDomination());
    }

    @Test
    void testRelegationVersOmegaMetAJourImpetuositeEtReinitialiseFacteurDomination() {
        Lycanthrope loupPsi1 = new Lycanthrope("Psi1", 'M', 25);
        Lycanthrope loupPsi2 = new Lycanthrope("Psi2", 'M', 26);
        meute.ajouterLycanthrope(loupPsi1);
        meute.ajouterLycanthrope(loupPsi2);

        loupPsi1.setRangDomination(RangHierarchie.PSI);
        loupPsi2.setRangDomination(RangHierarchie.PSI);
        loupPsi1.setFacteurDomination(0f);

        assertTrue(loupPsi1.relegation());

        assertEquals(RangHierarchie.OMEGA, loupPsi1.getRangDomination());
        assertEquals(50f, loupPsi1.getFacteurDomination());
        assertTrue(loupPsi1.getFacteurImpetuosite() < meute.moyenneImpetuosite(loupPsi1));
        assertFalse(loupPsi1.relegation());
    }
}
