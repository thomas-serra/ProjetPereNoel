package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.buildings.Chalet;
import src.buildings.MagicSchool;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.LivingSnowman;
import src.characters.creatures.NorthSpirit;
import src.characters.creatures.Reindeer;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.characters.humanoids.VisitingChild;
import src.events.Prank;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des farces des lutins.
 * Une farce est un événement ({@code Prank}) annoncé par le bâtiment du lutin ; son effet est écrit dans
 * {@code onPerceivedBy()}, pour que chaque personnage réagisse selon sa sorte.
 */
class PixiePrankTest {

    private Building magicSchool;
    private Pixie pranksterPixie;
    private PostmasterElf idleElf;
    private PostmasterElf workingElf;
    private ChristmasFairy workingFairy;
    private VisitingChild visitingChild;
    private LivingSnowman snowman;
    private Reindeer reindeer;

    /**
     * Crée un bâtiment, un lutin et les personnages qui vont percevoir les farces.
     */
    @BeforeEach
    void setUp() {
        Character.setTotalMagic(10);
        magicSchool = new MagicSchool(200f, 15);

        pranksterPixie = new Pixie("Puck", Sex.MALE, 80);
        pranksterPixie.transformation(); // devient farceur

        idleElf = new PostmasterElf("IdleElf", Sex.MALE, 100);
        workingElf = new PostmasterElf("WorkingElf", Sex.MALE, 110);
        workingFairy = new ChristmasFairy("WorkingFairy", Sex.FEMALE, 130);
        visitingChild = new VisitingChild("Timmy", Sex.MALE, 8);
        snowman = new LivingSnowman("Frosty", Sex.MALE, 2);
        reindeer = new Reindeer("Comet", Sex.MALE, 5);
    }

    /**
     * Vérifie qu'un lutin peut devenir farceur puis redevenir normal.
     * Être farceur est un booléen dans {@code Pixie} et pas une autre classe, car le lutin change d'état sans changer d'objet.
     */
    @Test
    void testPixieCanTransformIntoPranksterAndBack() {
        Pixie regularPixie = new Pixie("Tinker", Sex.FEMALE, 75);
        assertFalse(regularPixie.isPrankster());
        assertNull(regularPixie.makeAPrank(Prank.Type.MAGIC_MILK));

        regularPixie.transformation();
        assertTrue(regularPixie.isPrankster());
        assertNotNull(regularPixie.makeAPrank(Prank.Type.MAGIC_MILK));

        regularPixie.transformation();
        assertFalse(regularPixie.isPrankster());
        assertNull(regularPixie.makeAPrank(Prank.Type.ZIPLINE));
    }

    /**
     * Vérifie qu'une farce augmente la magie des humanoïdes qui ne travaillent pas, pas celle de ceux qui travaillent,
     * et baisse celle des créatures.
     * {@code onPerceivedBy()} regarde la sorte du personnage ({@code instanceof}) et le booléen {@code working} ;
     * le test vérifie chaque cas, ainsi que l'auteur, qui n'est pas touché.
     */
    @Test
    void testPrankIncreasesMagicOfIdleHumanoidsOnlyAndDecreasesMagicOfCreatures() {
        magicSchool.welcomeCharacter(pranksterPixie);
        magicSchool.welcomeCharacter(idleElf);
        magicSchool.welcomeCharacter(workingElf);
        magicSchool.welcomeCharacter(workingFairy);
        magicSchool.welcomeCharacter(visitingChild);
        magicSchool.welcomeCharacter(snowman);
        magicSchool.welcomeCharacter(reindeer);

        // Met workingElf et workingFairy au travail avant la farce
        workingElf.toWork();
        workingFairy.toWork();

        int pranksterMagicBefore = pranksterPixie.getMagicIndicator();
        int idleElfMagicBefore = idleElf.getMagicIndicator();
        int workingElfMagicBefore = workingElf.getMagicIndicator();
        int workingFairyMagicBefore = workingFairy.getMagicIndicator();
        int childMagicBefore = visitingChild.getMagicIndicator();
        int snowmanMagicBefore = snowman.getMagicIndicator();
        int reindeerMagicBefore = reindeer.getMagicIndicator();
        int totalMagicBefore = Character.getTotalMagic();

        pranksterPixie.makeAPrank(Prank.Type.MAGIC_MILK);

        // L'auteur de la farce ne change pas sa propre magie
        assertEquals(pranksterMagicBefore, pranksterPixie.getMagicIndicator());

        // Les humanoïdes qui ne travaillent pas gagnent de la magie de Noël (+1, et +2 pour VisitingChild)
        assertEquals(idleElfMagicBefore + 1, idleElf.getMagicIndicator());
        assertEquals(childMagicBefore + 2, visitingChild.getMagicIndicator());

        // Les humanoïdes au travail ne sont pas touchés
        assertEquals(workingElfMagicBefore, workingElf.getMagicIndicator());
        assertEquals(workingFairyMagicBefore, workingFairy.getMagicIndicator());

        // Les créatures perdent de la magie de Noël (-1 chacune)
        assertEquals(snowmanMagicBefore - 1, snowman.getMagicIndicator());
        assertEquals(reindeerMagicBefore - 1, reindeer.getMagicIndicator());

        // Changement de la magie totale : +1 (idleElf) + 2 (visitingChild) - 1 (snowman) - 1 (reindeer) = +1
        assertEquals(totalMagicBefore + 1, Character.getTotalMagic());
    }

    /**
     * Vérifie qu'un humanoïde qui arrête de travailler ou se repose profite de la farce suivante.
     * L'effet regarde l'état au moment où la farce est perçue, et pas un état gardé avant.
     */
    @Test
    void testHumanoidWhoStopsWorkingOrRestsGainsMagicOnNextPrank() {
        Chalet maleChalet = new Chalet(100f, 10, Sex.MALE);
        maleChalet.welcomeCharacter(pranksterPixie);
        maleChalet.welcomeCharacter(workingElf);

        workingElf.toWork();
        assertTrue(workingElf.isWorking());
        int magicWhileWorking = workingElf.getMagicIndicator();

        pranksterPixie.makeAPrank(Prank.Type.SOUP_DOWN);
        assertEquals(magicWhileWorking, workingElf.getMagicIndicator());

        // Se reposer dans le chalet arrête le travail
        maleChalet.humanoidRest(workingElf);
        assertFalse(workingElf.isWorking());

        pranksterPixie.makeAPrank(Prank.Type.TOILET_PAPER_ROLLS);
        assertEquals(magicWhileWorking + 1, workingElf.getMagicIndicator());
    }

    /**
     * Vérifie que toutes les sortes de farces peuvent être jouées, autant de fois qu'on veut.
     * Une nouvelle farce est créée à chaque fois, sans stock à vider ; les sortes sont une énumération, faciles à parcourir.
     */
    @Test
    void testAllPrankTypesAndUnlimitedQuantityWithoutStorage() {
        NorthSpirit spirit = new NorthSpirit("Boreas", Sex.MALE, 500);
        magicSchool.welcomeCharacter(pranksterPixie);
        magicSchool.welcomeCharacter(idleElf);
        magicSchool.welcomeCharacter(spirit);

        // Joue chaque sorte de farce prévue (Magic milk, Soup down, Rolled toilet paper, Wiggling eyes, Zipline, etc.)
        for (Prank.Type type : Prank.Type.values()) {
            Prank played = pranksterPixie.makeAPrank(type);
            assertNotNull(played);
            assertEquals(type, played.getType());
        }

        // Joue une farce personnalisée et 100 farces au hasard, pour vérifier qu'elles sont illimitées et sans stock
        assertNotNull(pranksterPixie.makeAPrank("Enchanted mistletoe"));
        for (int i = 0; i < 100; i++) {
            assertNotNull(pranksterPixie.makeAPrank());
        }

        int totalPranksPlayed = Prank.Type.values().length + 1 + 100;
        assertEquals(totalPranksPlayed, idleElf.getMagicIndicator());
        assertEquals(-totalPranksPlayed, spirit.getMagicIndicator());
    }

    /**
     * Vérifie que les personnages hors du bâtiment, ou qui en sont sortis, ne perçoivent pas la farce.
     * La farce passe par l'Observateur du bâtiment ; un personnage sorti est désabonné.
     */
    @Test
    void testCharactersOutsideOrWhoLeftDoNotPerceivePrank() {
        PostmasterElf outsideElf = new PostmasterElf("Outside", Sex.FEMALE, 95);
        magicSchool.welcomeCharacter(pranksterPixie);
        magicSchool.welcomeCharacter(idleElf);
        magicSchool.welcomeCharacter(snowman);

        snowman.leaveBuilding();

        pranksterPixie.makeAPrank(Prank.Type.ZIPLINE);

        assertEquals(1, idleElf.getMagicIndicator());
        assertEquals(0, outsideElf.getMagicIndicator());
        assertEquals(0, snowman.getMagicIndicator());
    }
}
