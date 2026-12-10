package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * Tests de la transformation d'un loup-garou en humain, pour un temps ou pour toujours.
 * La méthode reçoit la probabilité en paramètre, pour que les tests ne dépendent pas du hasard.
 */
class WerewolfTransformationTest {
    /**
     * Louve utilisée par chaque test, recréée avant chaque test.
     */
    Werewolf werewolf = new Werewolf("testName", Sex.FEMALE, 10);
    /**
     * Chance qu'une transformation en humain soit définitive : une probabilité égale la rend définitive.
     */
    double definitiveTransformationChance = werewolf.getHumanTransformationChance();

    /**
     * Crée une nouvelle louve, sous forme de loup.
     */
    @BeforeEach
    void setUp() {
        werewolf = new Werewolf("testName", Sex.FEMALE, 10);
    }

    /**
     * Vérifie qu'avec une probabilité au-dessus de la chance de transformation définitive, le loup devient un humain temporaire.
     * La forme est gardée dans une énumération ({@code TransformationState}) plutôt que dans des booléens,
     * pour qu'un loup-garou n'ait jamais deux formes à la fois.
     */
    @Test
    void testNormalHumanTransformation() {
        // Vérifie l'état après la transformation
        werewolf.humanTransformation(1);
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.TEMPORARY_HUMAN);
    }

    /**
     * Vérifie qu'un humain temporaire peut redevenir un loup.
     * {@code wolfTransformation()} n'accepte que l'état humain temporaire ; le test vérifie ce cas permis.
     */
    @Test
    void testWerewolfTransformation() {
        // Vérifie le retour de l'humain en loup-garou
        werewolf.humanTransformation(1);
        werewolf.wolfTransformation();
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.WOLF);
    }

    /**
     * Vérifie qu'avec une probabilité dans la chance de transformation définitive, le loup devient humain pour toujours.
     * La comparaison est {@code probability <= chance} ; le test donne exactement la chance pour vérifier cette limite.
     */
    @Test
    void testDefinitiveHumanTransformation() {
        werewolf.humanTransformation(definitiveTransformationChance);
        assertEquals(werewolf.getTransformationState(), Werewolf.TransformationState.DEFINITIVE_HUMAN);
    }

    /**
     * Vérifie qu'après une transformation définitive, le loup-garou n'est plus vivant.
     * Ce test est désactivé ({@code @Disabled}) : il n'est pas lancé pour l'instant.
     */
    @Disabled
    @Test
    void testLeavesPackAfterDefinitiveTransformation(){
        werewolf.humanTransformation(definitiveTransformationChance);
        assert(!werewolf.isAlive());
    }

    /**
     * Vérifie qu'après une transformation définitive, le loup-garou n'a plus de meute.
     * Ce test est désactivé ({@code @Disabled}) : il n'est pas lancé pour l'instant.
     */
    @Disabled
    @Test
    void testWerewolfDiesAfterDefinitiveTransformation() {
        werewolf.humanTransformation(definitiveTransformationChance);
        assertEquals(werewolf.getPack(), null);
    }

}