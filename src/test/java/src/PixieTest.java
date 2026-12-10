package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import src.characters.actions.Work;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.Pixie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du lutin : un humanoïde qui travaille, se divertit et se comporte en être fantastique.
 * Chaque activité est une interface ({@code Work}, {@code HaveFun}, {@code FantasticBeing}) et augmente sa magie de Noël.
 */
class PixieTest {
    /**
     * Lutin utilisé par chaque test, recréé avant chaque test.
     */
    private Pixie pixie;

    /**
     * Crée un nouveau lutin, pour que chaque test commence avec une magie à 0.
     */
    @BeforeEach
    void setUp() {
        pixie = new Pixie("Pip", Sex.MALE, 312);
    }

    /**
     * Vérifie qu'un lutin est un humanoïde qui travaille, se divertit et est un être fantastique.
     * Les activités sont des interfaces, pour que le reste du code puisse demander « sait-il travailler ? »
     * sans connaître la classe exacte du personnage.
     */
    @Test
    void isAHumanoidWhoWorksHasFunAndIsFantastic() {
        assertTrue(pixie instanceof Humanoids);
        assertTrue(pixie instanceof Work);
        assertTrue(pixie instanceof HaveFun);
        assertTrue(pixie instanceof FantasticBeing);
    }

    /**
     * Vérifie que travailler augmente la magie du lutin de 1.
     * {@code toWork()} passe par {@code increaseMagicLevel()} au lieu de changer la magie à la main,
     * pour que la magie totale du village soit mise à jour au même endroit.
     */
    @Test
    void workingRaisesMagic() {
        pixie.toWork();
        assertEquals(1, pixie.getMagicIndicator());
    }

    /**
     * Vérifie que se divertir augmente la magie du lutin de 1.
     * {@code toHaveFun()} passe aussi par {@code increaseMagicLevel()} ; le test vérifie que ce lien existe.
     */
    @Test
    void havingFunRaisesMagic() {
        pixie.toHaveFun();
        assertEquals(1, pixie.getMagicIndicator());
    }

    /**
     * Vérifie que se comporter en être fantastique augmente la magie du lutin de 1.
     * Même choix que pour les autres activités, une seule méthode fait monter la magie.
     */
    @Test
    void doingFantasticThingsRaisesMagic() {
        pixie.doFantasticThings();
        assertEquals(1, pixie.getMagicIndicator());
    }

    /**
     * Vérifie que les trois activités à la suite donnent une magie de 3.
     * La magie est ajoutée à la valeur actuelle, elle n'est jamais remplacée ; aucune activité ne doit effacer les autres.
     */
    @Test
    void eachActivityAddsMagic() {
        pixie.toWork();
        pixie.toHaveFun();
        pixie.doFantasticThings();
        assertEquals(3, pixie.getMagicIndicator());
    }
}
