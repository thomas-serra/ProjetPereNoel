package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;


class WerewolfTransformationTest {
    Werewolf werewolf = new Werewolf("testName", Sex.FEMALE, 10);
    double definitiveTransformationChance = werewolf.getHumanTransformationChance();

    @BeforeEach
    void setUp() {
        werewolf = new Werewolf("testName", Sex.FEMALE, 10);
    }

    @Test
    void testNormalHumanTransformation() {
        // Check the state after the transformation
        werewolf.humanTransformation(1);
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.TEMPORARY_HUMAN);
    }

    @Test
    void testWerewolfTransformation() {
        // Check the transformation from human back to werewolf
        werewolf.humanTransformation(1);
        werewolf.wolfTransformation();
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.WOLF);
    }

    @Test
    void testDefinitiveHumanTransformation() {
        werewolf.humanTransformation(definitiveTransformationChance);
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.DEFINITIVE_HUMAN);
    }

    @Disabled
    @Test
    void testLeavesPackAfterDefinitiveTransformation(){
        werewolf.humanTransformation(definitiveTransformationChance);
        assert(!werewolf.isAlive());
    }

    @Disabled
    @Test
    void testWerewolfDiesAfterDefinitiveTransformation() {
        werewolf.humanTransformation(definitiveTransformationChance);
        assertEquals(werewolf.getPack(), null);
    }

}