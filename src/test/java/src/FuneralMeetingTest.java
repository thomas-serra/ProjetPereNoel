package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Chalet;
import src.buildings.Enclosure;
import src.buildings.MagicSchool;
import src.buildings.PostOffice;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.NorthSpirit;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.events.FuneralMeeting;
import src.events.HowlChannel;
import src.village.Place;

import static org.junit.jupiter.api.Assertions.*;

class FuneralMeetingTest {

    private Chalet maleChalet;
    private PostOffice postOffice;
    private Werewolf werewolf;
    private PostmasterElf elf1;
    private PostmasterElf elf2;
    private Pixie pixie;

    @BeforeEach
    void setUp() {
        HowlChannel.getInstance().reset();
        Character.setTotalMagic(50);

        maleChalet = new Chalet(120f, 6, Sex.MALE);
        postOffice = new PostOffice(120f, 6);
        werewolf = new Werewolf("Fenrir", Sex.MALE, 30);
        elf1 = new PostmasterElf("Alabaster", Sex.MALE, 110);
        elf2 = new PostmasterElf("Bernard", Sex.MALE, 130);
        pixie = new Pixie("Puck", Sex.MALE, 85);
    }

    @Test
    void testFuneralMeetingIsAUniqueEncounter() {
        maleChalet.welcomeCharacter(elf1);
        elf1.sleep();
        werewolf.goToHumanoidBuilding(maleChalet);

        FuneralMeeting meeting = new FuneralMeeting(werewolf, elf1);
        maleChalet.announceEvent(meeting);

        assertTrue(meeting.hasOccurred());
        assertFalse(elf1.isAlive());
        assertTrue(elf1.isDevoured());
        assertSame(werewolf, elf1.getDevouredBy());

        // Cannot execute or announce the same funeral meeting a second time
        assertThrows(IllegalStateException.class, meeting::execute);
        assertThrows(IllegalStateException.class, () -> maleChalet.announceEvent(meeting));

        // Cannot create another funeral meeting for the same character
        assertThrows(IllegalStateException.class, () -> new FuneralMeeting(elf1));
        Werewolf secondWolf = new Werewolf("Skoll", Sex.MALE, 28);
        assertThrows(IllegalStateException.class, () -> new FuneralMeeting(secondWolf, elf1));
    }

    @Test
    void testWerewolfCanJoinHumanoidsOnlyUnderValidConditions() {
        // 1. Wolf-form werewolf who is not hungry cannot enter an empty or awake-guarded chalet or post office
        maleChalet.welcomeCharacter(elf1);
        postOffice.welcomeCharacter(elf2);
        assertFalse(werewolf.canAccessHumanoidBuilding(maleChalet));
        assertFalse(werewolf.canAccessHumanoidBuilding(postOffice));
        assertThrows(IllegalArgumentException.class, () -> maleChalet.welcomeCharacter(werewolf));
        assertThrows(IllegalArgumentException.class, () -> postOffice.welcomeCharacter(werewolf));
        assertThrows(IllegalStateException.class, () -> werewolf.goToHumanoidBuilding(maleChalet));

        // 2. When all humanoids inside the chalet fall asleep, wolf-form werewolf can sneak in
        elf1.sleep();
        assertTrue(werewolf.canAccessHumanoidBuilding(maleChalet));
        werewolf.goToHumanoidBuilding(maleChalet);
        assertSame(maleChalet, werewolf.getCurrentBuilding());
        werewolf.leaveBuilding();

        // 3. Disguised in TEMPORARY_HUMAN form (matching sex for chalet), werewolf can enter alongside awake humanoids
        elf1.wakeUp();
        werewolf.humanTransformation(1.0d);
        assertEquals(Werewolf.TransformationState.TEMPORARY_HUMAN, werewolf.getTransformationState());
        assertTrue(werewolf.canAccessHumanoidBuilding(maleChalet));
        assertTrue(werewolf.canAccessHumanoidBuilding(postOffice));

        Chalet femaleChalet = new Chalet(100f, 4, Sex.FEMALE);
        assertFalse(werewolf.canAccessHumanoidBuilding(femaleChalet));

        werewolf.goToHumanoidBuilding(postOffice);
        assertSame(postOffice, werewolf.getCurrentBuilding());

        // Inside the building, werewolf can transform back into WOLF form and devour
        werewolf.wolfTransformation();
        FuneralMeeting meeting = werewolf.devour(elf2);
        assertTrue(meeting.hasOccurred());
        assertFalse(elf2.isAlive());
    }

    @Test
    void testClosedEnclosureOrDifferentPackPlacePreventsWerewolfFromReachingHumanoids() {
        Enclosure<Werewolf> closedEnclosure = new Enclosure<>(200f, 5, true, Werewolf.class);
        closedEnclosure.open();
        closedEnclosure.welcomeCharacter(werewolf);
        closedEnclosure.close();

        maleChalet.welcomeCharacter(elf1);
        elf1.sleep();

        // Locked in a closed enclosure -> cannot leave to access humanoid chalet
        assertFalse(werewolf.canAccessHumanoidBuilding(maleChalet));
        assertThrows(IllegalStateException.class, () -> werewolf.goToHumanoidBuilding(maleChalet));

        // Once enclosure opens, werewolf can sneak into the sleeping chalet
        closedEnclosure.open();
        assertTrue(werewolf.canAccessHumanoidBuilding(maleChalet));

        // Pack werewolf bound to Place A cannot access a building in Place B, whereas a solitary werewolf can
        Place placeA = new Place("Wolf Woods", 3);
        Place placeB = new Place("Elf Village", 3);
        placeB.addBuilding(maleChalet);

        Werewolf femaleAlpha = new Werewolf("Luna", Sex.FEMALE, 27);
        werewolf.setDominationRank(HierarchyRank.ALPHA);
        femaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        Pack pack = new Pack("WoodsPack", new AlphaCouple(werewolf, femaleAlpha));
        placeA.addPack(pack);

        assertFalse(werewolf.canAccessHumanoidBuilding(maleChalet));

        Werewolf solitary = new Werewolf("LoneHunter", Sex.MALE, 26);
        placeA.addSolitaryWerewolf(solitary);
        assertTrue(solitary.canAccessHumanoidBuilding(maleChalet));
    }

    @Test
    void testHungryWerewolfCanInfiltrateAndRestoresHungerAfterDevouring() {
        postOffice.welcomeCharacter(elf1);

        // Make werewolf hungry by spending energy
        while (!werewolf.isHungry()) {
            werewolf.sleep();
            werewolf.rest();
            werewolf.wakeUp();
            werewolf.doActivity(false);
        }
        assertTrue(werewolf.isHungry());

        assertTrue(werewolf.canAccessHumanoidBuilding(postOffice));
        werewolf.goToHumanoidBuilding(postOffice);
        werewolf.devour(elf1);

        assertFalse(elf1.isAlive());
        assertFalse(postOffice.getLstCharacters().contains(elf1));
        assertEquals(Character.MAX_LEVEL, werewolf.getHungerLevel());
        assertFalse(werewolf.isHungry());
    }

    @Test
    void testSleepingHumanoidsAndWerewolfPredatorsArePrioritizedAndMoreDeadly() {
        NorthSpirit spirit = new NorthSpirit("Boreas", Sex.MALE, 400);

        elf1.wakeUp();
        elf2.sleep();

        // Vulnerability: sleeping > awake for all creatures, and werewolf > other creature in all states
        assertTrue(werewolf.getDevourProbability(elf2) > werewolf.getDevourProbability(elf1));
        assertTrue(spirit.getDevourProbability(elf2) > spirit.getDevourProbability(elf1));
        assertTrue(werewolf.getDevourProbability(elf1) > spirit.getDevourProbability(elf1));
        assertEquals(1.0d, werewolf.getDevourProbability(elf2));

        // Building-level funeral meeting prioritizes the Werewolf predator AND the sleeping humanoid victim
        MagicSchool school = new MagicSchool(200f, 10);
        school.welcomeCharacter(spirit);
        school.welcomeCharacter(werewolf);
        school.welcomeCharacter(elf1); // awake
        school.welcomeCharacter(elf2); // sleeping

        FuneralMeeting meeting = FuneralMeeting.triggerIn(school);

        assertSame(werewolf, meeting.getPredator());
        assertSame(elf2, meeting.getDeceased());
        assertTrue(meeting.wasVictimSleeping());
        assertFalse(elf2.isAlive());
        assertTrue(elf1.isAlive());
    }

    @Test
    void testChristmasMagicDropsDrasticallyOnlyWhenAwakeHumanoidsWitnessTheScene() {
        // Case 1: Victim is sleeping and the only other humanoid in the chalet is ALSO sleeping -> no witness, no magic loss
        maleChalet.welcomeCharacter(elf1);
        maleChalet.welcomeCharacter(elf2);
        elf1.sleep();
        elf2.sleep();

        int magicBeforeUnwitnessed = Character.getTotalMagic();
        int elf2MagicBefore = elf2.getMagicIndicator();

        werewolf.goToHumanoidBuilding(maleChalet);
        FuneralMeeting unwitnessedMeeting = werewolf.triggerFuneralMeeting();

        assertSame(elf1, unwitnessedMeeting.getDeceased());
        assertTrue(unwitnessedMeeting.getWitnesses().isEmpty());
        assertEquals(0, unwitnessedMeeting.getTotalMagicLoss());
        assertEquals(magicBeforeUnwitnessed, Character.getTotalMagic());
        assertEquals(elf2MagicBefore, elf2.getMagicIndicator());

        // Case 2: Two awake humanoids (elf2 woken up + pixie) witness a devouring -> drastic magic drop
        PostmasterElf victim3 = new PostmasterElf("Cedric", Sex.MALE, 95);
        maleChalet.welcomeCharacter(victim3);
        maleChalet.welcomeCharacter(pixie);
        victim3.sleep();
        elf2.wakeUp(); // elf2 and pixie are both awake witnesses!

        int magicBeforeWitnessed = Character.getTotalMagic();
        FuneralMeeting witnessedMeeting = werewolf.devour(victim3);

        assertEquals(2, witnessedMeeting.getWitnesses().size());
        assertTrue(witnessedMeeting.getWitnesses().contains(elf2));
        assertTrue(witnessedMeeting.getWitnesses().contains(pixie));
        assertEquals(2 * Character.DRASTIC_MAGIC_LOSS, witnessedMeeting.getTotalMagicLoss());
        assertEquals(magicBeforeWitnessed - 2 * Character.DRASTIC_MAGIC_LOSS, Character.getTotalMagic());
        assertEquals(-Character.DRASTIC_MAGIC_LOSS, elf2.getMagicIndicator());
        assertEquals(-Character.DRASTIC_MAGIC_LOSS, pixie.getMagicIndicator());
    }
}
