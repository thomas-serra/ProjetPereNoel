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

/**
 * Tests du bonhomme de neige vivant : une créature et un être fantastique qui fond s'il reste trop longtemps à l'intérieur.
 * La règle est faite avec un compteur de tours passés à l'intérieur et la constante {@code MAX_TURNS_INSIDE} (3).
 */
class LivingSnowmanTest {
    private LivingSnowman snowman;

    /**
     * Crée un nouveau bonhomme de neige, qui n'a pas fondu.
     */
    @BeforeEach
    void setUp() {
        snowman = new LivingSnowman("Frosty", Sex.MALE, 1);
    }

    /**
     * Vérifie que le bonhomme de neige est une créature et un être fantastique.
     * Il hérite de {@code Creature} et implémente {@code FantasticBeing}.
     */
    @Test
    void isACreatureAndAFantasticBeing() {
        assertTrue(snowman instanceof Creature);
        assertTrue(snowman instanceof FantasticBeing);
    }

    /**
     * Vérifie qu'un bonhomme de neige qui vient d'être créé n'a pas fondu.
     * Le booléen {@code isMelted} commence à faux et ne change qu'avec les tours ou {@code toMelt()}.
     */
    @Test
    void isNotMeltedAtFirst() {
        assertFalse(snowman.isMelted());
    }

    /**
     * Vérifie que 3 tours à l'intérieur ne le font pas fondre.
     * La condition est {@code counter > MAX_TURNS_INSIDE} et pas {@code >=} ; le test vérifie la limite exacte.
     */
    @Test
    void threeTurnsInsideDoNotMeltIt() {
        for (int i = 0; i < 3; i++) {
            snowman.spendTurn(true);
        }
        assertFalse(snowman.isMelted());
    }

    /**
     * Vérifie que le 4e tour de suite à l'intérieur le fait fondre.
     * C'est le premier tour qui dépasse la constante ; le test vérifie qu'il fond à ce moment-là.
     */
    @Test
    void fourthTurnInsideMeltsIt() {
        for (int i = 0; i < 4; i++) {
            snowman.spendTurn(true);
        }
        assertTrue(snowman.isMelted());
    }

    /**
     * Vérifie que sortir remet le compte à 0.
     * {@code spendTurn(false)} remet le compteur à 0, car seuls les tours de suite à l'intérieur comptent.
     */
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

    /**
     * Vérifie qu'il ne fond jamais en restant dehors.
     * Dehors, le compteur reste à 0 et ne peut donc jamais dépasser la limite.
     */
    @Test
    void neverMeltsOutside() {
        for (int i = 0; i < 10; i++) {
            snowman.spendTurn(false);
        }
        assertFalse(snowman.isMelted());
    }

    /**
     * Vérifie que le faire fondre directement le fait fondre tout de suite.
     * {@code toMelt()} est à part de {@code spendTurn()}, pour pouvoir le faire fondre sans attendre les tours.
     */
    @Test
    void toMeltMeltsItAtOnce() {
        snowman.toMelt();
        assertTrue(snowman.isMelted());
    }

    /**
     * Vérifie que se comporter en être fantastique augmente sa magie de 1.
     * {@code doFantasticThings()} passe par {@code increaseMagicLevel()}, comme toutes les activités.
     */
    @Test
    void doingFantasticThingsRaisesMagic() {
        snowman.doFantasticThings();
        assertEquals(1, snowman.getMagicIndicator());
    }
}
