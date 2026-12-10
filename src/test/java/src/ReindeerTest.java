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

/**
 * Tests du renne : une créature qui n'est pas un être fantastique.
 */
class ReindeerTest {
    private Reindeer reindeer;

    /**
     * Crée un nouveau renne avant chaque test.
     */
    @BeforeEach
    void setUp() {
        reindeer = new Reindeer("Comet", Sex.FEMALE, 8);
    }

    /**
     * Vérifie que le renne est une créature.
     * Il hérite de {@code Creature}, ce qui lui donne les règles des créatures (farces, enclos).
     */
    @Test
    void isACreature() {
        assertTrue(reindeer instanceof Creature);
    }

    /**
     * Vérifie que le renne n'est pas un être fantastique.
     * On n'a pas mis {@code FantasticBeing} sur {@code Creature}, mais seulement sur les créatures concernées ;
     * le test empêche de l'ajouter au renne par erreur.
     */
    @Test
    void isNotAFantasticBeing() {
        assertFalse(FantasticBeing.class.isInstance(reindeer));
    }

    /**
     * Vérifie que le renne garde le nom, le sexe et l'âge donnés à sa création.
     * Ces valeurs sont gérées par {@code Character} ; le test vérifie que le constructeur du renne les lui transmet.
     */
    @Test
    void storesNameSexAndAge() {
        assertEquals("Comet", reindeer.getName());
        assertEquals(Sex.FEMALE, reindeer.getSex());
        assertEquals(8, reindeer.getAge());
    }

    /**
     * Vérifie qu'un renne qui vient d'être créé peut agir.
     * La faim et la fatigue commencent au maximum, pour qu'un personnage neuf ne soit pas bloqué.
     */
    @Test
    void canActAtFirst() {
        assertTrue(reindeer.canAct());
    }
}
