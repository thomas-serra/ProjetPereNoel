package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.actions.HaveFun;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.VisitingChild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisitingChildTest {
    private VisitingChild child;

    @BeforeEach
    void setUp() {
        child = new VisitingChild("Lea", Sex.FEMALE, 7);
    }

    @Test
    void isAHumanoidWhoHasFun() {
        assertTrue(child instanceof Humanoids);
        assertTrue(child instanceof HaveFun);
    }

    @Test
    void havingFunRaisesMagicByTwo() {
        child.toHaveFun();
        assertEquals(2, child.getMagicIndicator());
    }

    @Test
    void havingFunTwiceRaisesMagicByFour() {
        child.toHaveFun();
        child.toHaveFun();
        assertEquals(4, child.getMagicIndicator());
    }

    @Test
    void magicCountsDoubleInTheVillageTotal() {
        int total = Character.getTotalMagic();
        child.increaseMagicLevel();
        assertEquals(total + 2, Character.getTotalMagic());
    }
}
