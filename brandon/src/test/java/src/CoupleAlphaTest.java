package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.personnages.creatures.Lycanthrope;
import src.personnages.creatures.lycanthrope.Meute.CoupleAlpha;
import src.personnages.creatures.lycanthrope.RangHierarchie;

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
}
