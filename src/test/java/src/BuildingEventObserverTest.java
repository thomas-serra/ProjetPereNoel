package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.buildings.Chalet;
import src.buildings.Enclosure;
import src.buildings.PostOffice;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.Reindeer;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.events.Event;
import src.events.FuneralMeeting;
import src.events.Prank;
import src.village.SantaClaus;

import static org.junit.jupiter.api.Assertions.*;

class BuildingEventObserverTest {

    private Building postOffice;
    private PostmasterElf elf;
    private Pixie pixie;

    @BeforeEach
    void setUp() {
        postOffice = new PostOffice(100f, 5);
        elf = new PostmasterElf("Alabaster", Sex.MALE, 120);
        pixie = new Pixie("Puck", Sex.MALE, 80);
    }

    @Test
    void testCharacterSubscribesWhenEnteringBuilding() {
        assertFalse(postOffice.isSubscribed(elf));
        assertNull(elf.getCurrentBuilding());

        postOffice.welcomeCharacter(elf);

        assertTrue(postOffice.isSubscribed(elf));
        assertSame(postOffice, elf.getCurrentBuilding());
        assertTrue(postOffice.getLstCharacters().contains(elf));
    }

    @Test
    void testEnterBuildingMethodSubscribesCharacter() {
        pixie.enterBuilding(postOffice);

        assertTrue(postOffice.isSubscribed(pixie));
        assertSame(postOffice, pixie.getCurrentBuilding());
    }

    @Test
    void testBuildingInformsAllSubscribedCharactersOfEvents() {
        PostmasterElf outsider = new PostmasterElf("Outsider", Sex.FEMALE, 90);
        postOffice.welcomeCharacter(elf);
        postOffice.welcomeCharacter(pixie);

        Prank prank = new Prank(Prank.Type.MAGIC_MILK);
        postOffice.announceEvent(prank);

        assertEquals(1, elf.getReceivedEvents().size());
        assertSame(prank, elf.getLastReceivedEvent());
        assertEquals("A prank is about to be played: Magic milk", prank.getDescription());

        assertEquals(1, pixie.getReceivedEvents().size());
        assertSame(prank, pixie.getLastReceivedEvent());

        assertTrue(outsider.getReceivedEvents().isEmpty());
    }

    @Test
    void testCharacterUnsubscribesWhenLeavingBuildingAndReceivesNoMoreEvents() {
        postOffice.welcomeCharacter(elf);
        postOffice.welcomeCharacter(pixie);

        Prank firstEvent = new Prank("Snowball ambush");
        postOffice.announceEvent(firstEvent);

        elf.leaveBuilding();

        assertFalse(postOffice.isSubscribed(elf));
        assertNull(elf.getCurrentBuilding());
        assertFalse(postOffice.getLstCharacters().contains(elf));

        Character deceased = new Character("OldOak", Sex.MALE, 300);
        FuneralMeeting secondEvent = new FuneralMeeting(deceased);
        postOffice.announceEvent(secondEvent);

        // elf left before the second event -> only received the first event
        assertEquals(1, elf.getReceivedEvents().size());
        assertSame(firstEvent, elf.getLastReceivedEvent());

        // pixie stayed inside -> received both events
        assertEquals(2, pixie.getReceivedEvents().size());
        assertSame(secondEvent, pixie.getLastReceivedEvent());
        assertEquals("A funeral meeting will be held in memory of OldOak", secondEvent.getDescription());
    }

    @Test
    void testRemoveCharacterDirectlyFromBuildingUnsubscribesCharacter() {
        postOffice.welcomeCharacter(elf);
        postOffice.removeCharacter(elf);

        assertFalse(postOffice.isSubscribed(elf));
        assertNull(elf.getCurrentBuilding());

        postOffice.announceEvent(new Prank(Prank.Type.ZIPLINE));
        assertTrue(elf.getReceivedEvents().isEmpty());
    }

    @Test
    void testTransferBetweenBuildingsUpdatesSubscriptions() {
        Chalet maleChalet = new Chalet(80f, 4, Sex.MALE);
        postOffice.welcomeCharacter(elf);

        SantaClaus.getInstance().transferCharacter(elf, postOffice, maleChalet);

        assertFalse(postOffice.isSubscribed(elf));
        assertTrue(maleChalet.isSubscribed(elf));
        assertSame(maleChalet, elf.getCurrentBuilding());

        postOffice.announceEvent(new Prank(Prank.Type.SOUP_DOWN));
        assertTrue(elf.getReceivedEvents().isEmpty());

        Prank chaletEvent = new Prank(Prank.Type.TOILET_PAPER_ROLLS);
        maleChalet.announceEvent(chaletEvent);
        assertEquals(1, elf.getReceivedEvents().size());
        assertSame(chaletEvent, elf.getLastReceivedEvent());
    }

    @Test
    void testFailedTransferKeepsOriginalSubscription() {
        Chalet femaleChalet = new Chalet(80f, 4, Sex.FEMALE);
        postOffice.welcomeCharacter(elf);

        assertThrows(
                IllegalArgumentException.class,
                () -> SantaClaus.getInstance().transferCharacter(elf, postOffice, femaleChalet)
        );

        assertTrue(postOffice.isSubscribed(elf));
        assertFalse(femaleChalet.isSubscribed(elf));
        assertSame(postOffice, elf.getCurrentBuilding());
    }

    @Test
    void testPixiePranksterTriggersPrankEventInCurrentBuilding() {
        postOffice.welcomeCharacter(elf);
        postOffice.welcomeCharacter(pixie);

        // Not a prankster yet -> no prank announced
        pixie.makeAPrank(Prank.Type.RESTLESS_EYES);
        assertTrue(elf.getReceivedEvents().isEmpty());

        // Transforms into prankster -> announces prank in the building
        pixie.transformation();
        pixie.makeAPrank(Prank.Type.RESTLESS_EYES);

        assertEquals(1, elf.getReceivedEvents().size());
        assertInstanceOf(Prank.class, elf.getLastReceivedEvent());
        assertEquals(Prank.Type.RESTLESS_EYES, ((Prank) elf.getLastReceivedEvent()).getType());
        assertEquals("Wiggling eyes", ((Prank) elf.getLastReceivedEvent()).getPrankName());
    }

    @Test
    void testEnclosureSubscriptionAndCustomEvent() {
        Enclosure<Reindeer> reindeerEnclosure = new Enclosure<>(200f, 6, false, Reindeer.class);
        Reindeer rudolph = new Reindeer("Rudolph", Sex.MALE, 7);

        reindeerEnclosure.welcomeCharacter(rudolph);
        assertTrue(reindeerEnclosure.isSubscribed(rudolph));

        Event feedingEvent = new Event("Feeding") {
            @Override
            public String getDescription() {
                return "Carrots are about to be distributed";
            }
        };
        reindeerEnclosure.announceEvent(feedingEvent);

        assertSame(feedingEvent, rudolph.getLastReceivedEvent());
        assertEquals("Feeding: Carrots are about to be distributed", feedingEvent.toString());
    }

    @Test
    void testValidationErrors() {
        assertThrows(IllegalStateException.class, () -> elf.leaveBuilding());
        assertThrows(IllegalArgumentException.class, () -> postOffice.removeCharacter(elf));
        assertThrows(IllegalArgumentException.class, () -> postOffice.announceEvent(null));
        assertThrows(IllegalArgumentException.class, () -> new Prank(""));
        assertThrows(IllegalArgumentException.class, () -> new FuneralMeeting(null));

        postOffice.close();
        assertThrows(IllegalArgumentException.class, () -> postOffice.welcomeCharacter(elf));
        assertFalse(postOffice.isSubscribed(elf));
    }
}
