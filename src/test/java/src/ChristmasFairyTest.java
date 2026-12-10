package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.actions.Work;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Humanoids;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChristmasFairyTest {
    private ChristmasFairy fairy;

    @BeforeEach
    void setUp() {
        fairy = new ChristmasFairy("Etincelle", Sex.FEMALE, 150);
    }

    @Test
    void isAHumanoidWhoWorks() {
        assertTrue(fairy instanceof Humanoids);
        assertTrue(fairy instanceof Work);
    }

    @Test
    void doesNotWorkAtFirst() {
        assertFalse(fairy.isWorking());
    }

    @Test
    void workingRaisesMagic() {
        fairy.toWork();
        assertEquals(1, fairy.getMagicIndicator());
    }

    @Test
    void workingPutsHerAtWork() {
        fairy.toWork();
        assertTrue(fairy.isWorking());
    }

    @Test
    void stoppingWorkEndsHerWork() {
        fairy.toWork();
        fairy.stopWorking();
        assertFalse(fairy.isWorking());
    }

    @Test
    void restingEndsHerWork() {
        fairy.toWork();
        fairy.activity(false);
        assertFalse(fairy.isWorking());
    }

    @Test
    void isAFantasticBeing() {
        assertTrue(fairy instanceof FantasticBeing);
    }

    @Test
    void doingFantasticThingsRaisesMagic() {
        fairy.doFantasticThings();
        assertEquals(1, fairy.getMagicIndicator());
    }
}
