package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.humanoids.Pixie;
import src.events.Howl;
import src.events.HowlChannel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des réponses aux hurlements d'appartenance à la meute.
 * La chance de réponse des autres meutes peut être fixée, pour que les tests ne dépendent pas du hasard.
 */
class WerewolfHowlTest {

    private Pack packNorth;
    private Werewolf northMaleAlpha;
    private Werewolf northFemaleAlpha;
    private Werewolf northBeta;

    private Pack packSouth;
    private Werewolf southMaleAlpha;
    private Werewolf southFemaleAlpha;

    private Werewolf solitaryWolf;

    /**
     * Crée deux meutes et un loup-garou solitaire.
     */
    @BeforeEach
    void setUp() {
        HowlChannel.getInstance().reset();

        northMaleAlpha = new Werewolf("Fenrir", Sex.MALE, 30);
        northMaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        northFemaleAlpha = new Werewolf("Luna", Sex.FEMALE, 28);
        northFemaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        packNorth = new Pack("NorthPack", new AlphaCouple(northMaleAlpha, northFemaleAlpha));

        northBeta = new Werewolf("Ragnar", Sex.MALE, 24);
        packNorth.addWerewolf(northBeta);
        northBeta.setDominationRank(HierarchyRank.BETA);

        southMaleAlpha = new Werewolf("Skoll", Sex.MALE, 32);
        southMaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        southFemaleAlpha = new Werewolf("Hati", Sex.FEMALE, 29);
        southFemaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        packSouth = new Pack("SouthPack", new AlphaCouple(southMaleAlpha, southFemaleAlpha));

        // Désactive par défaut les réponses au hasard de SouthPack, sauf quand un test les vérifie exprès
        southMaleAlpha.setOtherPackHowlResponseChance(0.0d);
        southFemaleAlpha.setOtherPackHowlResponseChance(0.0d);

        solitaryWolf = new Werewolf("Ghost", Sex.MALE, 25);
    }

    /**
     * Vide le canal des hurlements après chaque test.
     * Le canal est un singleton, il garde donc son état d'un test à l'autre : sans ce nettoyage, les tests se gêneraient.
     */
    @AfterEach
    void tearDown() {
        HowlChannel.getInstance().reset();
    }

    /**
     * Vérifie que tous les membres de la meute répondent une seule fois au hurlement d'appartenance.
     * Les hurlements émis pendant une diffusion sont mis dans une file d'attente, et une réponse n'est jamais suivie d'une autre réponse.
     */
    @Test
    void testPackAffiliationHowlMakesAllPackMembersRespondOnceWithoutRecursion() {
        Howl initial = northMaleAlpha.howlPackAffiliation();

        assertFalse(initial.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, initial.getType());
        assertEquals("NorthPack", initial.getPackName());
        assertSame(northMaleAlpha, initial.getEmitter());

        // L'émetteur n'a émis que le premier hurlement (pas de nouvelle émission en chaîne)
        assertEquals(1, northMaleAlpha.getEmittedHowls().size());

        // Chaque autre membre de NorthPack a émis exactement un hurlement de réponse de la même sorte
        assertEquals(1, northFemaleAlpha.getEmittedHowls().size());
        Howl femaleResponse = northFemaleAlpha.getEmittedHowls().get(0);
        assertTrue(femaleResponse.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, femaleResponse.getType());
        assertEquals("NorthPack", femaleResponse.getPackName());
        assertSame(northMaleAlpha, femaleResponse.getTarget());

        assertEquals(1, northBeta.getEmittedHowls().size());
        Howl betaResponse = northBeta.getEmittedHowls().get(0);
        assertTrue(betaResponse.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, betaResponse.getType());
        assertEquals("NorthPack", betaResponse.getPackName());
        assertSame(northMaleAlpha, betaResponse.getTarget());

        // L'émetteur a entendu les deux réponses de sa meute, et l'historique global contient 1 premier hurlement + 2 réponses = 3
        assertEquals(2, northMaleAlpha.getHeardHowls().size());
        assertEquals(3, HowlChannel.getInstance().getHistory().size());
    }

    /**
     * Vérifie que les membres d'une autre meute peuvent répondre avec leur propre hurlement, sans réponses en chaîne.
     * {@code respondToPackAffiliation()} refuse de répondre à une réponse ; le test vérifie qu'il n'y a pas de boucle.
     */
    @Test
    void testOtherPackMembersCanRespondWithTheirOwnHowlWithoutRecursion() {
        southMaleAlpha.setOtherPackHowlResponseChance(1.0d);
        southFemaleAlpha.setOtherPackHowlResponseChance(0.0d);

        northMaleAlpha.howl(Howl.Type.PACK_AFFILIATION);

        // Les membres de NorthPack ont répondu une fois chacun
        assertEquals(1, northMaleAlpha.getEmittedHowls().size());
        assertEquals(1, northFemaleAlpha.getEmittedHowls().size());
        assertEquals(1, northBeta.getEmittedHowls().size());

        // Le mâle alpha de SouthPack (chance 1.0) a répondu par son propre hurlement d'appartenance, sans réponses en chaîne
        assertEquals(1, southMaleAlpha.getEmittedHowls().size());
        Howl southResponse = southMaleAlpha.getEmittedHowls().get(0);
        assertTrue(southResponse.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, southResponse.getType());
        assertEquals("SouthPack", southResponse.getPackName());
        assertSame(northMaleAlpha, southResponse.getTarget());

        // La femelle alpha de SouthPack (chance 0.0) n'a pas répondu, même en entendant southResponse
        assertTrue(southFemaleAlpha.getEmittedHowls().isEmpty());

        List<Howl> history = HowlChannel.getInstance().getHistory();
        assertEquals(4, history.size());
    }

    /**
     * Vérifie que les autres meutes ne répondent que si la probabilité est dans leur chance de réponse.
     * La comparaison est {@code probabilité <= chance} ; le test essaie une valeur dans le seuil et une au-dessus.
     */
    @Test
    void testOtherPackResponseProbabilityThresholdIsRespected() {
        Howl initial = new Howl(Howl.Type.PACK_AFFILIATION, northMaleAlpha, null, false);
        southMaleAlpha.setOtherPackHowlResponseChance(0.5d);

        // Au-dessus du seuil -> pas de réponse
        southMaleAlpha.onHowlHeard(initial, 0.8d);
        assertTrue(southMaleAlpha.getEmittedHowls().isEmpty());

        // Dans le seuil -> répond une fois
        southMaleAlpha.onHowlHeard(initial, 0.3d);
        assertEquals(1, southMaleAlpha.getEmittedHowls().size());
        assertTrue(southMaleAlpha.getEmittedHowls().get(0).isResponse());
        assertEquals("SouthPack", southMaleAlpha.getEmittedHowls().get(0).getPackName());
    }

    /**
     * Vérifie qu'un solitaire ne peut pas hurler son appartenance et ne répond pas.
     * {@code onHowlHeard()} s'arrête tout de suite pour un solitaire ; il entend, mais ne répond pas.
     */
    @Test
    void testSolitaryWolfCannotEmitPackAffiliationAndDoesNotRespond() {
        assertThrows(IllegalStateException.class, () -> solitaryWolf.howl(Howl.Type.PACK_AFFILIATION));
        assertThrows(IllegalStateException.class, () -> solitaryWolf.howlPackAffiliation());

        northMaleAlpha.howlPackAffiliation();

        // Le loup solitaire entend tous les hurlements sur le canal global, mais ne répond jamais
        assertTrue(solitaryWolf.getEmittedHowls().isEmpty());
        assertEquals(3, solitaryWolf.getHeardHowls().size());
    }

    /**
     * Vérifie qu'un loup-garou sous forme humaine, ou mort, ne peut pas hurler et ne répond pas.
     * Toutes les émissions passent par {@code canHowl()}, qui regarde la vie et la forme ; le contrôle est à un seul endroit.
     */
    @Test
    void testHumanFormOrDeadWerewolfCannotHowlAndDoesNotRespond() {
        northBeta.humanTransformation(1.0d); // humain temporaire
        assertFalse(northBeta.canHowl());
        assertThrows(IllegalStateException.class, () -> northBeta.howlPackAffiliation());

        southFemaleAlpha.humanTransformation(0.0d); // mort / humain définitif
        assertFalse(southFemaleAlpha.isAlive());
        assertFalse(southFemaleAlpha.canHowl());
        assertThrows(IllegalStateException.class, () -> southFemaleAlpha.howl(Howl.Type.AGGRESSION));

        northMaleAlpha.howlPackAffiliation();

        assertTrue(northBeta.getEmittedHowls().isEmpty());
        assertTrue(southFemaleAlpha.getEmittedHowls().isEmpty());
        assertEquals(1, northFemaleAlpha.getEmittedHowls().size());
    }

    /**
     * Vérifie que les autres personnages entendent aussi les hurlements, et que les hurlements autres que
     * l'appartenance ne provoquent pas de réponses automatiques.
     * {@code onHowlHeard()} est dans {@code Character}, donc tout personnage entend ;
     * seul {@code Werewolf} la redéfinit pour répondre, et seulement à l'appartenance.
     */
    @Test
    void testOtherCharactersHearHowlsGloballyAndNonPackHowlsDoNotAutoChain() {
        Pixie pixie = new Pixie("Puck", Sex.MALE, 100);
        southMaleAlpha.setOtherPackHowlResponseChance(1.0d);

        northMaleAlpha.howl(Howl.Type.DOMINATION, northBeta);

        assertEquals(1, northMaleAlpha.getEmittedHowls().size());
        assertTrue(northFemaleAlpha.getEmittedHowls().isEmpty());
        assertTrue(northBeta.getEmittedHowls().isEmpty());
        assertTrue(southMaleAlpha.getEmittedHowls().isEmpty());
        assertEquals(1, pixie.getHeardHowls().size());
        assertEquals(Howl.Type.DOMINATION, pixie.getLastHeardHowl().getType());
    }
}
