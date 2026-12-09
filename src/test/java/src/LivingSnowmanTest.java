package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.creatures.Creature;
import src.characters.creatures.LivingSnowman;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LivingSnowmanTest {
    private LivingSnowman snowman;

    @BeforeEach
    void setUp() {
        snowman = new LivingSnowman("Frosty", Sex.MALE, 1);
    }

    @Test
    void isACreatureAndAFantasticBeing() {
        assertTrue(snowman instanceof Creature);
        assertTrue(snowman instanceof FantasticBeing);
    }

    @Test
    void isNotMeltedAtFirst() {
        assertFalse(snowman.isMelted());
    }

    @Test
    void threeTurnsInsideDoNotMeltIt() {
        for (int i = 0; i < 3; i++) {
            snowman.spendTurn(true);
        }
        assertFalse(snowman.isMelted());
    }

    @Test
    void fourthTurnInsideMeltsIt() {
        for (int i = 0; i < 4; i++) {
            snowman.spendTurn(true);
        }
        assertTrue(snowman.isMelted());
    }

    @Test
    void goingOutsideResetsTheCount() {
        for (int i = 0; i < 3; i++) {
            snowman.spendTurn(true);
        }
        snowman.spendTurn(false);
        for (int i = 0; i < 3; i++) {
            snowman.spendTurn(true);
        }
        assertFalse(snowman.isMelted());
    }

    @Test
    void neverMeltsOutside() {
        for (int i = 0; i < 10; i++) {
            snowman.spendTurn(false);
        }
        assertFalse(snowman.isMelted());
    }

    @Test
    void toMeltMeltsItAtOnce() {
        snowman.toMelt();
        assertTrue(snowman.isMelted());
    }

    @Test
    void doingFantasticThingsRaisesMagic() {
        snowman.doFantasticThings();
        assertEquals(1, snowman.getMagicIndicator());
    }
}
