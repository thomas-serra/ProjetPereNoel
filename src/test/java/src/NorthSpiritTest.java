package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.creatures.Creature;
import src.characters.creatures.NorthSpirit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'esprit du Nord : une créature qui est aussi un être fantastique.
 */
class NorthSpiritTest {
    private NorthSpirit spirit;

    /**
     * Crée un nouvel esprit du Nord, pour que chaque test commence avec une magie à 0.
     */
    @BeforeEach
    void setUp() {
        spirit = new NorthSpirit("Aurora", Sex.FEMALE, 1000);
    }

    /**
     * Vérifie que l'esprit du Nord est une créature.
     * Il hérite de {@code Creature}, ce qui lui donne les règles des créatures.
     */
    @Test
    void isACreature() {
        assertTrue(spirit instanceof Creature);
    }

    /**
     * Vérifie que l'esprit garde le nom, le sexe et l'âge donnés à sa création.
     * Ces valeurs sont gérées par {@code Character} ; le test vérifie que le constructeur les lui transmet.
     */
    @Test
    void storesNameSexAndAge() {
        assertEquals("Aurora", spirit.getName());
        assertEquals(Sex.FEMALE, spirit.getSex());
        assertEquals(1000, spirit.getAge());
    }

    /**
     * Vérifie qu'un esprit qui vient d'être créé peut agir.
     * La faim et la fatigue commencent au maximum, pour qu'un personnage neuf ne soit pas bloqué.
     */
    @Test
    void canActAtFirst() {
        assertTrue(spirit.canAct());
    }

    /**
     * Vérifie que l'esprit du Nord est un être fantastique.
     * Il implémente {@code FantasticBeing}, contrairement au renne ; le test vérifie qu'on ne l'a pas oublié.
     */
    @Test
    void isAFantasticBeing() {
        assertTrue(spirit instanceof FantasticBeing);
    }

    /**
     * Vérifie que se comporter en être fantastique augmente sa magie de 1.
     * {@code doFantasticThings()} passe par {@code increaseMagicLevel()}, comme toutes les activités.
     */
    @Test
    void doingFantasticThingsRaisesMagic() {
        spirit.doFantasticThings();
        assertEquals(1, spirit.getMagicIndicator());
    }
}
