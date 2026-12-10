package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.creatures.Creature;
import src.characters.creatures.NorthSpirit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NorthSpiritTest {
    private NorthSpirit spirit;

    @BeforeEach
    void setUp() {
        spirit = new NorthSpirit("Aurora", Sex.FEMALE, 1000);
    }

    @Test
    void isACreature() {
        assertTrue(spirit instanceof Creature);
    }

    @Test
    void storesNameSexAndAge() {
        assertEquals("Aurora", spirit.getName());
        assertEquals(Sex.FEMALE, spirit.getSex());
        assertEquals(1000, spirit.getAge());
    }

    @Test
    void canActAtFirst() {
        assertTrue(spirit.canAct());
    }

    @Test
    void isAFantasticBeing() {
        assertTrue(spirit instanceof FantasticBeing);
    }

    @Test
    void doingFantasticThingsRaisesMagic() {
        spirit.doFantasticThings();
        assertEquals(1, spirit.getMagicIndicator());
    }
}
