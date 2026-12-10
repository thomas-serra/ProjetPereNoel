package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Confectionery;
import src.buildings.Enclosure;
import src.buildings.MagicSchool;
import src.buildings.Playground;
import src.buildings.PostOffice;
import src.buildings.Shop;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.actions.FantasticBeing;
import src.characters.creatures.Reindeer;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.characters.humanoids.VisitingChild;
import src.modules.Food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des activités que chaque sorte de bâtiment fait faire automatiquement à ses occupants,
 * à chaque unité de temps, avec {@code performActivities()}.
 */
class BuildingActivitiesTest {

    /**
     * Remet la magie totale à sa valeur de départ, car elle est partagée entre tous les tests.
     */
    @BeforeEach
    void setUp() {
        Character.resetTotalMagic();
    }

    /**
     * Remet la magie totale à sa valeur de départ, pour ne pas gêner les autres classes de test.
     */
    @AfterEach
    void tearDown() {
        Character.resetTotalMagic();
    }

    /**
     * Vérifie qu'un elfe postier travaille tout seul au bureau de poste.
     * {@code PostOffice.performActivities()} réutilise {@code toWork()}, qui vérifie que l'elfe est bien dans le bâtiment.
     */
    @Test
    void postOfficeMakesPostmasterElvesWork() {
        PostOffice postOffice = new PostOffice(120f, 10);
        PostmasterElf elf = new PostmasterElf("Felix", Sex.MALE, 480);
        postOffice.welcomeCharacter(elf);

        postOffice.performActivities();

        assertTrue(elf.isWorking());
        assertEquals(1, elf.getMagicIndicator());
    }

    /**
     * Vérifie qu'un personnage mange un biscuit à la confiserie.
     * La confiserie passe par {@code restore()}, qui appelle {@code eat()} : la faim ne dépasse donc jamais le maximum.
     */
    @Test
    void confectioneryFeedsCharacters() {
        Confectionery confectionery = new Confectionery(110f, 8);
        Pixie pixie = new Pixie("Pip", Sex.MALE, 312);
        confectionery.welcomeCharacter(pixie);
        pixie.decreaseHungerLevel(30);

        confectionery.performActivities();

        assertEquals(Character.MAX_LEVEL - 30 + Food.COOKIE.getNutritionalValue(), pixie.getHungerLevel());
    }

    /**
     * Vérifie qu'un lutin, à l'aire de jeux, se divertit et se comporte en être fantastique.
     * L'aire de jeux réutilise les méthodes de l'école de magie et de la boutique, au lieu de refaire ces activités.
     */
    @Test
    void playgroundLetsPixiesHaveFunAndActFantastic() {
        Playground playground = new Playground(150f, 10);
        Pixie pixie = new Pixie("Pip", Sex.MALE, 312);
        playground.welcomeCharacter(pixie);

        playground.performActivities();

        assertEquals(2, pixie.getMagicIndicator());
    }

    /**
     * Vérifie qu'un enfant visiteur ne se divertit qu'une fois par unité de temps à l'aire de jeux.
     * Il se divertit déjà dans tous les bâtiments ({@code Building.performActivities()}) : l'aire de jeux l'ignore
     * pour ne pas compter deux fois sa magie.
     */
    @Test
    void playgroundDoesNotCountVisitingChildrenTwice() {
        Playground playground = new Playground(150f, 10);
        VisitingChild child = new VisitingChild("Lea", Sex.FEMALE, 7);
        playground.welcomeCharacter(child);

        playground.performActivities();

        assertEquals(2, child.getMagicIndicator());
    }

    /**
     * Vérifie qu'un lutin se divertit à la boutique de jouets, et qu'une créature ne peut pas y entrer.
     * La boutique redéfinit {@code welcomeCharacter()} pour refuser les créatures avant de les accueillir.
     */
    @Test
    void shopLetsCharactersHaveFunAndRefusesCreatures() {
        Shop shop = new Shop(100f, 6);
        Pixie pixie = new Pixie("Pip", Sex.MALE, 312);
        shop.welcomeCharacter(pixie);

        shop.performActivities();

        assertEquals(1, pixie.getMagicIndicator());
        assertThrows(IllegalArgumentException.class, () -> shop.welcomeCharacter(new Reindeer("Comet", Sex.FEMALE, 8)));
    }

    /**
     * Vérifie qu'un renne récupère de la fatigue dans son enclos.
     * L'enclos ne fait reposer que la sorte de créature qu'il accueille, grâce à sa classe générique.
     */
    @Test
    void enclosureLetsCreaturesRest() {
        Enclosure<Reindeer> enclosure = new Enclosure<>(250f, 8, false, Reindeer.class);
        Reindeer reindeer = new Reindeer("Comet", Sex.FEMALE, 8);
        enclosure.welcomeCharacter(reindeer);
        reindeer.decreaseTiredLevel(50);

        enclosure.performActivities();

        assertEquals(Character.MAX_LEVEL - 50 + Character.REST_RECOVERY, reindeer.getTiredLevel());
    }

    /**
     * Vérifie qu'un loup-garou est un être fantastique, et qu'il s'en comporte comme tel à l'école de magie.
     * {@code Werewolf} implémente {@code FantasticBeing} ; seul un loup vivant sous forme de loup gagne de la magie.
     */
    @Test
    void werewolvesAreFantasticBeingsAtTheMagicSchool() {
        MagicSchool school = new MagicSchool(150f, 12);
        Werewolf werewolf = new Werewolf("Fenrir", Sex.MALE, 25);
        school.welcomeCharacter(werewolf);

        school.performActivities();

        assertTrue(FantasticBeing.class.isInstance(werewolf));
        assertEquals(1, werewolf.getMagicIndicator());
    }
}
