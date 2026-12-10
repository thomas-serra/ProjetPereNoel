package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.buildings.Chalet;
import src.buildings.ClockTower;
import src.buildings.Confectionery;
import src.buildings.HouseOfSantaClaus;
import src.buildings.MagicSchool;
import src.buildings.Playground;
import src.buildings.Workshop;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.LivingSnowman;
import src.characters.creatures.NorthSpirit;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.characters.humanoids.VisitingChild;
import src.events.FuneralMeeting;
import src.village.Place;
import src.village.SantaClaus;
import src.village.Zone;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la simulation du village : activités automatiques dans les bâtiments, rencontres funèbres,
 * victoire, défaite, boucle du temps et bâtiments uniques.
 */
class SimulationTest {

    /**
     * Générateur aléatoire qui renvoie toujours la plus petite valeur, pour que les tests ne dépendent pas du hasard :
     * avec lui, une rencontre funèbre a toujours lieu.
     */
    private static final Random ALWAYS_LOWEST = new Random() {
        @Override
        public double nextDouble() {
            return 0.0;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    };

    /**
     * Sortie où les tests écrivent ce qu'affiche la partie.
     */
    private ByteArrayOutputStream output;

    /**
     * Remet la magie totale à sa valeur de départ, car elle est partagée entre tous les tests.
     */
    @BeforeEach
    void setUp() {
        Character.resetTotalMagic();
        output = new ByteArrayOutputStream();
    }

    /**
     * Remet la magie totale à sa valeur de départ, pour ne pas gêner les autres classes de test.
     */
    @AfterEach
    void tearDown() {
        Character.resetTotalMagic();
    }

    /**
     * Crée une zone d'un seul lieu qui contient les bâtiments donnés.
     *
     * @param buildings les bâtiments du lieu
     * @return la zone
     */
    private Zone villageWith(Building... buildings) {
        Place place = new Place("Test Place", 10);
        for (Building building : buildings) {
            place.addBuilding(building);
        }
        Zone zone = new Zone("Test Village");
        zone.addPlace(place);
        return zone;
    }

    /**
     * Vérifie qu'un lutin dans l'atelier travaille tout seul quand le temps passe.
     * La boucle du temps appelle {@code performActivities()} sur chaque bâtiment, et chaque sorte de bâtiment
     * la redéfinit avec ses propres activités.
     */
    @Test
    void charactersDoTheActivitiesOfTheirBuilding() {
        Workshop workshop = new Workshop(100f, 5);
        Pixie pixie = new Pixie("Pip", Sex.MALE, 312);
        workshop.welcomeCharacter(pixie);

        workshop.performActivities();

        assertTrue(pixie.isWorking());
        assertEquals(1, pixie.getMagicIndicator());
    }

    /**
     * Vérifie qu'un enfant visiteur se divertit dans n'importe quel bâtiment, et que sa magie compte double.
     * Cette activité est écrite une seule fois, dans {@code Building.performActivities()}, que toutes les sous-classes appellent.
     */
    @Test
    void visitingChildrenHaveFunEverywhere() {
        Chalet chalet = new Chalet(80f, 4, Sex.FEMALE);
        VisitingChild child = new VisitingChild("Lea", Sex.FEMALE, 7);
        chalet.welcomeCharacter(child);

        chalet.performActivities();

        assertEquals(2, child.getMagicIndicator());
    }

    /**
     * Vérifie qu'un humanoïde dans un chalet récupère de la fatigue quand le temps passe.
     * Le chalet le fait dormir, se reposer, puis le réveille, pour qu'il puisse de nouveau agir ensuite.
     */
    @Test
    void humanoidsRestInChalets() {
        Chalet chalet = new Chalet(80f, 4, Sex.FEMALE);
        ChristmasFairy fairy = new ChristmasFairy("Noelle", Sex.FEMALE, 180);
        chalet.welcomeCharacter(fairy);
        fairy.decreaseTiredLevel(50);

        chalet.performActivities();

        assertEquals(Character.MAX_LEVEL - 50 + Character.REST_RECOVERY, fairy.getTiredLevel());
        assertFalse(fairy.isSleeping());
    }

    /**
     * Vérifie qu'un bâtiment sale mais occupé ne peut pas être entretenu.
     * {@code maintainBuilding()} vérifie que le bâtiment est vide, car on ne nettoie pas un bâtiment plein.
     */
    @Test
    void occupiedBuildingCannotBeMaintained() {
        Chalet chalet = new Chalet(80f, 4, Sex.FEMALE);
        chalet.setCleanlinessDegree(10.0);
        chalet.welcomeCharacter(new ChristmasFairy("Noelle", Sex.FEMALE, 180));

        assertThrows(IllegalArgumentException.class, chalet::maintainBuilding);
        assertEquals(10.0, chalet.getCleanlinessDegree());
    }

    /**
     * Vérifie qu'un humanoïde peut se faire dévorer dans un bâtiment où se trouve une créature,
     * et que les humanoïdes qui y assistent perdent beaucoup de magie.
     * Le générateur aléatoire est fixé pour que la rencontre funèbre ait toujours lieu.
     */
    @Test
    void humanoidCanBeDevouredAndWitnessesLoseMagic() {
        MagicSchool school = new MagicSchool(150f, 10);
        Pixie victim = new Pixie("Jingle", Sex.FEMALE, 205);
        Pixie witness = new Pixie("Pip", Sex.MALE, 312);
        school.welcomeCharacter(victim);
        school.welcomeCharacter(witness);
        school.welcomeCharacter(new NorthSpirit("Aurora", Sex.FEMALE, 1000));
        Zone village = villageWith(school);

        village.advanceTime(ALWAYS_LOWEST);

        assertFalse(school.getLstCharacters().contains(victim));
        assertEquals(1 - FuneralMeeting.MAGIC_LOSS, witness.getMagicIndicator());
    }

    /**
     * Vérifie qu'une rencontre funèbre ne fait pas perdre de magie aux créatures.
     * {@code FuneralMeeting.onPerceivedBy()} ne touche que les humanoïdes.
     */
    @Test
    void funeralMeetingDoesNotAffectCreatures() {
        NorthSpirit spirit = new NorthSpirit("Aurora", Sex.FEMALE, 1000);
        new FuneralMeeting(new Pixie("Jingle", Sex.FEMALE, 205)).onPerceivedBy(spirit);

        assertEquals(0, spirit.getMagicIndicator());
    }

    /**
     * Vérifie que la partie est gagnée quand la magie totale atteint le seuil de victoire.
     * La victoire est calculée par {@code isGameWon()} avec la constante {@code WIN_THRESHOLD}, comme la défaite.
     */
    @Test
    void gameIsWonWhenTotalMagicReachesTheThreshold() {
        Character.setTotalMagic(Character.WIN_THRESHOLD - 1);
        assertFalse(Character.isGameWon());
        Character.setTotalMagic(Character.WIN_THRESHOLD);
        assertTrue(Character.isGameWon());
    }

    /**
     * Vérifie qu'une partie se termine par une victoire quand les activités font atteindre le seuil.
     * La boucle vérifie la victoire après chaque unité de temps, avant de passer la main au Père Noël.
     */
    @Test
    void playEndsWithAVictory() {
        Workshop workshop = new Workshop(100f, 5);
        workshop.welcomeCharacter(new Pixie("Pip", Sex.MALE, 312));
        Zone village = villageWith(workshop);
        Character.setTotalMagic(Character.WIN_THRESHOLD - 1);

        boolean won = village.play(ALWAYS_LOWEST, new Scanner(""), new PrintStream(output), 5);

        assertTrue(won);
        assertTrue(output.toString().contains("You win!"));
    }

    /**
     * Vérifie qu'une partie se termine par une défaite quand la magie totale tombe à 0.
     * Un chalet sale fait perdre de la magie à son occupant à chaque unité de temps.
     */
    @Test
    void playEndsWithADefeat() {
        Chalet chalet = new Chalet(80f, 4, Sex.FEMALE);
        chalet.setCleanlinessDegree(10.0);
        chalet.welcomeCharacter(new ChristmasFairy("Noelle", Sex.FEMALE, 180));
        Zone village = villageWith(chalet);
        Character.setTotalMagic(1);

        boolean won = village.play(ALWAYS_LOWEST, new Scanner(""), new PrintStream(output), 5);

        assertFalse(won);
        assertTrue(output.toString().contains("You lose!"));
    }

    /**
     * Vérifie que la partie continue d'une unité de temps à l'autre, jusqu'à ce que le Père Noël quitte le village.
     * Le menu renvoie si le Père Noël quitte ; la boucle ne s'arrête que dans ce cas, ou en fin de partie.
     */
    @Test
    void playGoesOnUntilSantaClausLeaves() {
        Zone village = villageWith(new Workshop(100f, 5));

        boolean won = village.play(ALWAYS_LOWEST, new Scanner("1\n1\n1\n0\n"), new PrintStream(output), 1);

        String text = output.toString();
        assertFalse(won);
        assertTrue(text.contains("=== Time interval 1 ==="));
        assertTrue(text.contains("Santa Claus leaves the village. See you soon!"));
    }

    /**
     * Vérifie que le choix 6 du menu affiche le nombre de personnages du village et leurs bâtiments.
     * L'affichage ne compte pas comme une action, comme l'affichage des bâtiments.
     */
    @Test
    void menuDisplaysTheCharactersOfTheVillage() {
        Workshop workshop = new Workshop(100f, 5);
        workshop.setName("Workshop");
        workshop.welcomeCharacter(new Pixie("Pip", Sex.MALE, 312));

        SantaClaus.getInstance().openMenu(List.of(workshop), new Scanner("6\n0\n"), new PrintStream(output), 1);

        String text = output.toString();
        assertTrue(text.contains("=== Characters of the village: 1 ==="));
        assertTrue(text.contains("Workshop:"));
        assertTrue(text.contains("Pip"));
    }

    /**
     * Vérifie que le village ne peut avoir qu'une maison du Père Noël et qu'une tour de l'horloge,
     * même si on essaie de les mettre dans des lieux différents de la même zone.
     * La vérification est faite à l'ajout d'un bâtiment dans un lieu et à l'ajout d'un lieu dans une zone.
     */
    @Test
    void villageHasOnlyOneHouseOfSantaClausAndOneClockTower() {
        Place first = new Place("First", 5);
        first.addBuilding(new HouseOfSantaClaus(100f));
        first.addBuilding(new ClockTower(50f));
        assertThrows(IllegalArgumentException.class, () -> first.addBuilding(new HouseOfSantaClaus(100f)));

        Zone zone = new Zone("Village");
        zone.addPlace(first);
        Place second = new Place("Second", 5);
        zone.addPlace(second);
        assertThrows(IllegalArgumentException.class, () -> second.addBuilding(new ClockTower(50f)));

        Place third = new Place("Third", 5);
        third.addBuilding(new HouseOfSantaClaus(100f));
        assertThrows(IllegalArgumentException.class, () -> zone.addPlace(third));
    }

    /**
     * Vérifie qu'un lutin peut faire une farce pendant que le temps passe, puis redevient un lutin normal.
     * La boucle du temps le rend farceur seulement le temps de la farce, car le sujet dit qu'il l'est temporairement ;
     * l'humanoïde qui ne travaille pas à côté de lui gagne de la magie.
     */
    @Test
    void pixieCanPlayAPrankWhileTimePasses() {
        Chalet chalet = new Chalet(80f, 4, Sex.MALE);
        Pixie prankster = new Pixie("Pip", Sex.MALE, 312);
        PostmasterElf idleElf = new PostmasterElf("Bernard", Sex.MALE, 520);
        chalet.welcomeCharacter(prankster);
        chalet.welcomeCharacter(idleElf);
        Zone village = villageWith(chalet);

        village.advanceTime(ALWAYS_LOWEST);

        assertEquals(1, idleElf.getMagicIndicator());
        assertFalse(prankster.isPrankster());
    }

    /**
     * Vérifie qu'un bonhomme de neige resté plus de 3 unités de temps à l'intérieur fond et quitte son bâtiment.
     * La boucle du temps lui fait passer un tour à chaque unité de temps, avec {@code spendTurn()}.
     */
    @Test
    void snowmanStayingInsideMeltsAndLeavesItsBuilding() {
        Confectionery confectionery = new Confectionery(110f, 8);
        LivingSnowman snowman = new LivingSnowman("Frosty", Sex.MALE, 1);
        confectionery.welcomeCharacter(snowman);
        Zone village = villageWith(confectionery);

        for (int i = 0; i < 4; i++) {
            village.advanceTime(ALWAYS_LOWEST);
        }

        assertTrue(snowman.isMelted());
        assertFalse(confectionery.getLstCharacters().contains(snowman));
    }

    /**
     * Vérifie qu'un bonhomme de neige ne fond jamais à l'aire de jeux.
     * L'aire de jeux est en plein air : la boucle du temps lui fait passer ses tours à l'extérieur.
     */
    @Test
    void snowmanNeverMeltsAtThePlayground() {
        Playground playground = new Playground(150f, 10);
        LivingSnowman snowman = new LivingSnowman("Frosty", Sex.MALE, 1);
        playground.welcomeCharacter(snowman);
        Zone village = villageWith(playground);

        for (int i = 0; i < 10; i++) {
            village.advanceTime(ALWAYS_LOWEST);
        }

        assertFalse(snowman.isMelted());
        assertTrue(playground.getLstCharacters().contains(snowman));
    }
}
