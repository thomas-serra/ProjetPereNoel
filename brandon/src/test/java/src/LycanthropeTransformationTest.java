package src;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import src.personnages.creatures.Lycanthrope;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;


class LycanthropeTransformationTest {
    Lycanthrope lycanthrope = new Lycanthrope("nomTest", 'F', 10);;
    double probaTransfoDef = lycanthrope.getChanceTransfoHumainDef();

    @BeforeEach
    void setUp() {
        lycanthrope = new Lycanthrope("nomTest", 'F', 10);
    }

    @Test
    void testTransformationEnHumainNormale() {
        // On teste L'etat  se trouve après la transfo
        lycanthrope.transformationHumain(1);
        assertEquals(lycanthrope.getEtatTransformation(),Lycanthrope.EtatTransformation.HUMAIN_TEMPORAIRE);
    }

    @Test
    void testTransformationEnLycanthrope() {
        // On teste la transformation de l'humain en lycanthrope
        lycanthrope.transformationHumain(1);
        lycanthrope.transformationLoup();
        assertEquals(lycanthrope.getEtatTransformation(), Lycanthrope.EtatTransformation.LOUP);
    }

    @Test
    void testTransformationEnHumainDefinitive() {
        lycanthrope.transformationHumain(probaTransfoDef);
        assertEquals(lycanthrope.getEtatTransformation(), Lycanthrope.EtatTransformation.HUMAIN_DEFINITIF);
    }

    @Disabled
    @Test
    void testQuitteMeuteApresTransfoDef(){
        lycanthrope.transformationHumain(probaTransfoDef);
        assert(!lycanthrope.estVivant());
    }

    @Disabled
    @Test
    void testMortLycanthropeApresTransfoDef() {
        lycanthrope.transformationHumain(probaTransfoDef);
        assertEquals(lycanthrope.getMeute(),null);
    }

}