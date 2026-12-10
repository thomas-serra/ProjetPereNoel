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

/**
 * Tests des événements annoncés par les bâtiments, faits avec le modèle de conception Observateur.
 * Un bâtiment est un {@code Observable} et chaque personnage un {@code Observer} :
 * le personnage est abonné quand il entre, et désabonné quand il sort.
 */
class BuildingEventObserverTest {

    private Building postOffice;
    private PostmasterElf elf;
    private Pixie pixie;

    /**
     * Crée les bâtiments et les personnages utilisés par les tests.
     */
    @BeforeEach
    void setUp() {
        postOffice = new PostOffice(100f, 5);
        elf = new PostmasterElf("Alabaster", Sex.MALE, 120);
        pixie = new Pixie("Puck", Sex.MALE, 80);
    }

    /**
     * Vérifie qu'un personnage accueilli dans un bâtiment y est abonné.
     * L'abonnement est fait dans {@code welcomeCharacter()}, pour qu'on ne puisse pas entrer sans être abonné.
     */
    @Test
    void testCharacterSubscribesWhenEnteringBuilding() {
        assertFalse(postOffice.isSubscribed(elf));
        assertNull(elf.getCurrentBuilding());

        postOffice.welcomeCharacter(elf);

        assertTrue(postOffice.isSubscribed(elf));
        assertSame(postOffice, elf.getCurrentBuilding());
        assertTrue(postOffice.getLstCharacters().contains(elf));
    }

    /**
     * Vérifie qu'entrer soi-même dans un bâtiment abonne aussi le personnage.
     * {@code enterBuilding()} appelle {@code welcomeCharacter()} au lieu de refaire le travail ; le test vérifie ce lien.
     */
    @Test
    void testEnterBuildingMethodSubscribesCharacter() {
        pixie.enterBuilding(postOffice);

        assertTrue(postOffice.isSubscribed(pixie));
        assertSame(postOffice, pixie.getCurrentBuilding());
    }

    /**
     * Vérifie que tous les personnages abonnés reçoivent l'événement annoncé.
     * Le bâtiment ne connaît pas ses observateurs un par un, il les parcourt tous ; le test vérifie qu'aucun n'est oublié.
     */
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

    /**
     * Vérifie qu'un personnage qui sort du bâtiment n'est plus abonné et ne reçoit plus d'événements.
     * Le désabonnement est fait dans {@code removeCharacter()}, le seul chemin pour sortir.
     */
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

        // l'elfe est sorti avant le deuxième événement -> il n'a reçu que le premier
        assertEquals(1, elf.getReceivedEvents().size());
        assertSame(firstEvent, elf.getLastReceivedEvent());

        // le lutin est resté dedans -> il a reçu les deux événements
        assertEquals(2, pixie.getReceivedEvents().size());
        assertSame(secondEvent, pixie.getLastReceivedEvent());
        assertEquals("A funeral meeting will be held in memory of OldOak", secondEvent.getDescription());
    }

    /**
     * Vérifie que retirer un personnage depuis le bâtiment le désabonne aussi.
     * Que le personnage sorte lui-même ou que le bâtiment le retire, c'est la même méthode qui désabonne.
     */
    @Test
    void testRemoveCharacterDirectlyFromBuildingUnsubscribesCharacter() {
        postOffice.welcomeCharacter(elf);
        postOffice.removeCharacter(elf);

        assertFalse(postOffice.isSubscribed(elf));
        assertNull(elf.getCurrentBuilding());

        postOffice.announceEvent(new Prank(Prank.Type.ZIPLINE));
        assertTrue(elf.getReceivedEvents().isEmpty());
    }

    /**
     * Vérifie qu'un personnage qui change de bâtiment est désabonné de l'ancien et abonné au nouveau.
     * En entrant dans un bâtiment, le personnage quitte d'abord l'ancien ; il n'est donc jamais abonné à deux bâtiments.
     */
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

    /**
     * Vérifie qu'un transfert refusé laisse le personnage abonné à son bâtiment d'origine.
     * {@code transferCharacter()} fait d'abord entrer le personnage à l'arrivée ; si l'arrivée le refuse, il n'a pas encore quitté le départ.
     */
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

    /**
     * Vérifie qu'un lutin farceur annonce sa farce dans son bâtiment, et qu'un lutin normal ne le fait pas.
     * Une farce est un événement comme les autres, envoyé par le bâtiment du lutin ; on réutilise l'Observateur.
     */
    @Test
    void testPixiePranksterTriggersPrankEventInCurrentBuilding() {
        postOffice.welcomeCharacter(elf);
        postOffice.welcomeCharacter(pixie);

        // Pas encore farceur -> aucune farce annoncée
        pixie.makeAPrank(Prank.Type.RESTLESS_EYES);
        assertTrue(elf.getReceivedEvents().isEmpty());

        // Devient farceur -> annonce la farce dans le bâtiment
        pixie.transformation();
        pixie.makeAPrank(Prank.Type.RESTLESS_EYES);

        assertEquals(1, elf.getReceivedEvents().size());
        assertInstanceOf(Prank.class, elf.getLastReceivedEvent());
        assertEquals(Prank.Type.RESTLESS_EYES, ((Prank) elf.getLastReceivedEvent()).getType());
        assertEquals("Wiggling eyes", ((Prank) elf.getLastReceivedEvent()).getPrankName());
    }

    /**
     * Vérifie qu'une créature dans un enclos est abonnée et reçoit un nouvel événement créé pour l'occasion.
     * {@code Event} est une classe abstraite, pour pouvoir créer de nouvelles sortes d'événements sans changer les bâtiments.
     */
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

    /**
     * Vérifie que les actions impossibles sont refusées : sortir sans être dans un bâtiment, annoncer un événement null,
     * créer une farce sans nom ou une rencontre funèbre sans défunt, entrer dans un bâtiment fermé.
     * Chaque méthode vérifie ses paramètres et lève une exception, au lieu de laisser un état faux.
     */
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
