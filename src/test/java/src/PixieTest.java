package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import src.characters.actions.Work;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.Pixie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PixieTest {
    private Pixie pixie;

    @BeforeEach
    void setUp() {
        pixie = new Pixie("Pip", Sex.MALE, 312);
    }

    @Test
    void isAHumanoidWhoWorksHasFunAndIsFantastic() {
        assertTrue(pixie instanceof Humanoids);
        assertTrue(pixie instanceof Work);
        assertTrue(pixie instanceof HaveFun);
        assertTrue(pixie instanceof FantasticBeing);
    }

    @Test
    void workingRaisesMagic() {
        pixie.toWork();
        assertEquals(1, pixie.getMagicIndicator());
    }

    @Test
    void havingFunRaisesMagic() {
        pixie.toHaveFun();
        assertEquals(1, pixie.getMagicIndicator());
    }

    @Test
    void doingFantasticThingsRaisesMagic() {
        pixie.doFantasticThings();
        assertEquals(1, pixie.getMagicIndicator());
    }

    @Test
    void eachActivityAddsMagic() {
        pixie.toWork();
        pixie.toHaveFun();
        pixie.doFantasticThings();
        assertEquals(3, pixie.getMagicIndicator());
    }
}
