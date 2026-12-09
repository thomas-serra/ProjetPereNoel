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

class PixiePrankTest {

    private Building magicSchool;
    private Pixie pranksterPixie;
    private PostmasterElf idleElf;
    private PostmasterElf workingElf;
    private ChristmasFairy workingFairy;
    private VisitingChild visitingChild;
    private LivingSnowman snowman;
    private Reindeer reindeer;

    @BeforeEach
    void setUp() {
        Character.setTotalMagic(10);
        magicSchool = new MagicSchool(200f, 15);

        pranksterPixie = new Pixie("Puck", Sex.MALE, 80);
        pranksterPixie.transformation(); // becomes a prankster

        idleElf = new PostmasterElf("IdleElf", Sex.MALE, 100);
        workingElf = new PostmasterElf("WorkingElf", Sex.MALE, 110);
        workingFairy = new ChristmasFairy("WorkingFairy", Sex.FEMALE, 130);
        visitingChild = new VisitingChild("Timmy", Sex.MALE, 8);
        snowman = new LivingSnowman("Frosty", Sex.MALE, 2);
        reindeer = new Reindeer("Comet", Sex.MALE, 5);
    }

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

    @Test
    void testPrankIncreasesMagicOfIdleHumanoidsOnlyAndDecreasesMagicOfCreatures() {
        magicSchool.welcomeCharacter(pranksterPixie);
        magicSchool.welcomeCharacter(idleElf);
        magicSchool.welcomeCharacter(workingElf);
        magicSchool.welcomeCharacter(workingFairy);
        magicSchool.welcomeCharacter(visitingChild);
        magicSchool.welcomeCharacter(snowman);
        magicSchool.welcomeCharacter(reindeer);

        // Put workingElf and workingFairy to work before the prank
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

        // Prankster author does not change its own magic
        assertEquals(pranksterMagicBefore, pranksterPixie.getMagicIndicator());

        // Idle humanoids gain Christmas magic (+1, and +2 for VisitingChild)
        assertEquals(idleElfMagicBefore + 1, idleElf.getMagicIndicator());
        assertEquals(childMagicBefore + 2, visitingChild.getMagicIndicator());

        // Working humanoids are unaffected while at work
        assertEquals(workingElfMagicBefore, workingElf.getMagicIndicator());
        assertEquals(workingFairyMagicBefore, workingFairy.getMagicIndicator());

        // Creatures lose Christmas magic (-1 each)
        assertEquals(snowmanMagicBefore - 1, snowman.getMagicIndicator());
        assertEquals(reindeerMagicBefore - 1, reindeer.getMagicIndicator());

        // Net global magic delta: +1 (idleElf) + 2 (visitingChild) - 1 (snowman) - 1 (reindeer) = +1
        assertEquals(totalMagicBefore + 1, Character.getTotalMagic());
    }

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

        // Resting in the chalet stops work
        maleChalet.humanoidRest(workingElf);
        assertFalse(workingElf.isWorking());

        pranksterPixie.makeAPrank(Prank.Type.TOILET_PAPER_ROLLS);
        assertEquals(magicWhileWorking + 1, workingElf.getMagicIndicator());
    }

    @Test
    void testAllPrankTypesAndUnlimitedQuantityWithoutStorage() {
        NorthSpirit spirit = new NorthSpirit("Boreas", Sex.MALE, 500);
        magicSchool.welcomeCharacter(pranksterPixie);
        magicSchool.welcomeCharacter(idleElf);
        magicSchool.welcomeCharacter(spirit);

        // Play every predefined prank type (Magic milk, Soup down, Rolled toilet paper, Wiggling eyes, Zipline, etc.)
        for (Prank.Type type : Prank.Type.values()) {
            Prank played = pranksterPixie.makeAPrank(type);
            assertNotNull(played);
            assertEquals(type, played.getType());
        }

        // Play a custom prank and 100 random pranks to verify unlimited quantity & zero stock limit
        assertNotNull(pranksterPixie.makeAPrank("Enchanted mistletoe"));
        for (int i = 0; i < 100; i++) {
            assertNotNull(pranksterPixie.makeAPrank());
        }

        int totalPranksPlayed = Prank.Type.values().length + 1 + 100;
        assertEquals(totalPranksPlayed, idleElf.getMagicIndicator());
        assertEquals(-totalPranksPlayed, spirit.getMagicIndicator());
    }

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
