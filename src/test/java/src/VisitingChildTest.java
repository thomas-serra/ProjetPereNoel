package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.actions.HaveFun;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.VisitingChild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'enfant visiteur : un humanoïde qui se divertit et dont la magie de Noël compte double.
 */
class VisitingChildTest {
    private VisitingChild child;

    /**
     * Crée un nouvel enfant visiteur, pour que chaque test commence avec une magie à 0.
     */
    @BeforeEach
    void setUp() {
        child = new VisitingChild("Lea", Sex.FEMALE, 7);
    }

    /**
     * Vérifie que l'enfant visiteur est un humanoïde qui sait se divertir.
     * Il hérite de {@code Humanoids} et implémente seulement {@code HaveFun}, car il ne travaille pas.
     */
    @Test
    void isAHumanoidWhoHasFun() {
        assertTrue(child instanceof Humanoids);
        assertTrue(child instanceof HaveFun);
    }

    /**
     * Vérifie que se divertir augmente la magie de l'enfant de 2.
     * Le double est fait en redéfinissant {@code increaseMagicLevel()} dans {@code VisitingChild},
     * sans toucher aux autres personnages.
     */
    @Test
    void havingFunRaisesMagicByTwo() {
        child.toHaveFun();
        assertEquals(2, child.getMagicIndicator());
    }

    /**
     * Vérifie que se divertir deux fois augmente la magie de 4.
     * La redéfinition doit s'appliquer à chaque appel, pas seulement au premier.
     */
    @Test
    void havingFunTwiceRaisesMagicByFour() {
        child.toHaveFun();
        child.toHaveFun();
        assertEquals(4, child.getMagicIndicator());
    }

    /**
     * Vérifie que la magie de l'enfant compte aussi double dans la magie totale du village.
     * La redéfinition passe par {@code setMagicIndicator()}, qui met à jour le total ;
     * le test vérifie que le double n'est pas perdu en chemin.
     */
    @Test
    void magicCountsDoubleInTheVillageTotal() {
        int total = Character.getTotalMagic();
        child.increaseMagicLevel();
        assertEquals(total + 2, Character.getTotalMagic());
    }
}
