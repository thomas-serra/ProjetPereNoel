package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.creatures.Creature;
import src.characters.creatures.Reindeer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReindeerTest {
    private Reindeer reindeer;

    @BeforeEach
    void setUp() {
        reindeer = new Reindeer("Comet", Sex.FEMALE, 8);
    }

    @Test
    void isACreature() {
        assertTrue(reindeer instanceof Creature);
    }

    @Test
    void isNotAFantasticBeing() {
        assertFalse(reindeer instanceof FantasticBeing);
    }

    @Test
    void storesNameSexAndAge() {
        assertEquals("Comet", reindeer.getName());
        assertEquals(Sex.FEMALE, reindeer.getSex());
        assertEquals(8, reindeer.getAge());
    }

    @Test
    void canActAtFirst() {
        assertTrue(reindeer.canAct());
    }
}
