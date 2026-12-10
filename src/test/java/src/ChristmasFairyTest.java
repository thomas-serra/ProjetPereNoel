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

/**
 * Tests de la fée de Noël : une humanoïde qui travaille et qui est un être fantastique.
 * Être au travail est gardé dans un booléen, car il change l'effet des farces.
 */
class ChristmasFairyTest {
    private ChristmasFairy fairy;

    /**
     * Crée une nouvelle fée, pour que chaque test commence avec une magie à 0 et sans travail.
     */
    @BeforeEach
    void setUp() {
        fairy = new ChristmasFairy("Etincelle", Sex.FEMALE, 150);
    }

    /**
     * Vérifie que la fée est une humanoïde qui sait travailler.
     * Elle hérite de {@code Humanoids} et implémente {@code Work}.
     */
    @Test
    void isAHumanoidWhoWorks() {
        assertTrue(fairy instanceof Humanoids);
        assertTrue(fairy instanceof Work);
    }

    /**
     * Vérifie qu'une fée qui vient d'être créée n'est pas au travail.
     * Le booléen {@code working} commence à faux, sinon elle ne profiterait pas des farces dès le début.
     */
    @Test
    void doesNotWorkAtFirst() {
        assertFalse(fairy.isWorking());
    }

    /**
     * Vérifie que travailler augmente la magie de la fée de 1.
     * {@code toWork()} passe par {@code increaseMagicLevel()}, qui met aussi à jour la magie totale.
     */
    @Test
    void workingRaisesMagic() {
        fairy.toWork();
        assertEquals(1, fairy.getMagicIndicator());
    }

    /**
     * Vérifie que travailler met la fée au travail.
     * {@code toWork()} met {@code working} à vrai ; c'est ce booléen que les farces regardent.
     */
    @Test
    void workingPutsHerAtWork() {
        fairy.toWork();
        assertTrue(fairy.isWorking());
    }

    /**
     * Vérifie qu'arrêter de travailler termine son travail.
     * {@code stopWorking()} remet le booléen à faux, pour qu'elle profite de nouveau des farces.
     */
    @Test
    void stoppingWorkEndsHerWork() {
        fairy.toWork();
        fairy.stopWorking();
        assertFalse(fairy.isWorking());
    }

    /**
     * Vérifie que se reposer termine aussi son travail.
     * {@code Humanoids} redéfinit {@code activity(false)} pour arrêter le travail,
     * au lieu de le refaire dans chaque humanoïde.
     */
    @Test
    void restingEndsHerWork() {
        fairy.toWork();
        fairy.activity(false);
        assertFalse(fairy.isWorking());
    }

    /**
     * Vérifie que la fée est un être fantastique.
     * Elle implémente {@code FantasticBeing} en plus de {@code Work} ; Java permet plusieurs interfaces.
     */
    @Test
    void isAFantasticBeing() {
        assertTrue(fairy instanceof FantasticBeing);
    }

    /**
     * Vérifie que se comporter en être fantastique augmente sa magie de 1.
     * {@code doFantasticThings()} passe aussi par {@code increaseMagicLevel()}.
     */
    @Test
    void doingFantasticThingsRaisesMagic() {
        fairy.doFantasticThings();
        assertEquals(1, fairy.getMagicIndicator());
    }
}
