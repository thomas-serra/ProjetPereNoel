package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.Work;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.PostmasterElf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'elfe postier : un humanoïde dont l'activité propre est le travail.
 */
class PostmasterElfTest {
    private PostmasterElf elf;

    /**
     * Crée un nouvel elfe postier, pour que chaque test commence avec une magie à 0.
     */
    @BeforeEach
    void setUp() {
        elf = new PostmasterElf("Felix", Sex.MALE, 480);
    }

    /**
     * Vérifie que l'elfe postier est un humanoïde qui sait travailler.
     * Il hérite de {@code Humanoids} et implémente {@code Work}, ce qui lui donne les règles des humanoïdes
     * (farces, chalets) et l'activité de travail.
     */
    @Test
    void isAHumanoidWhoWorks() {
        assertTrue(elf instanceof Humanoids);
        assertTrue(elf instanceof Work);
    }

    /**
     * Vérifie que travailler augmente la magie de l'elfe de 1.
     * {@code toWork()} appelle {@code increaseMagicLevel()}, qui met aussi à jour la magie totale.
     */
    @Test
    void workingRaisesMagic() {
        elf.toWork();
        assertEquals(1, elf.getMagicIndicator());
    }

    /**
     * Vérifie que travailler deux fois augmente la magie de 2.
     * La magie est ajoutée à chaque appel ; le test vérifie qu'elle n'est pas remise à 1.
     */
    @Test
    void workingTwiceRaisesMagicTwice() {
        elf.toWork();
        elf.toWork();
        assertEquals(2, elf.getMagicIndicator());
    }
}
