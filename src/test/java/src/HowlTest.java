package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.PostOffice;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.Pack.AlphaCouple;
import src.characters.humanoids.PostmasterElf;
import src.events.Howl;
import src.events.HowlChannel;
import src.village.Place;
import src.village.Zone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des hurlements des loups-garous dans tout le monde.
 * Les hurlements passent par un canal unique ({@code HowlChannel}, modèle Singleton) et pas par les bâtiments,
 * pour être entendus de n'importe où.
 */
class HowlTest {

    private Werewolf alphaMaleA;
    private Werewolf alphaFemaleA;
    private Werewolf betaMaleA;
    private Werewolf omegaMaleA;
    private Pack packA;

    private Werewolf alphaMaleB;
    private Werewolf alphaFemaleB;
    private Werewolf gammaMaleB;
    private Pack packB;

    /**
     * Crée deux meutes de colonies différentes, dans des zones et des lieux différents, et un loup-garou solitaire.
     */
    @BeforeEach
    void setUp() {
        HowlChannel.getInstance().reset();

        alphaMaleA = new Werewolf("Fenrir", Sex.MALE, 30);
        alphaMaleA.setDominationRank(HierarchyRank.ALPHA);
        alphaFemaleA = new Werewolf("Luna", Sex.FEMALE, 28);
        alphaFemaleA.setDominationRank(HierarchyRank.ALPHA);
        packA = new Pack("NorthernClan", new AlphaCouple(alphaMaleA, alphaFemaleA));

        betaMaleA = new Werewolf("Remus", Sex.MALE, 25);
        omegaMaleA = new Werewolf("PuckWolf", Sex.MALE, 20);
        packA.addWerewolf(betaMaleA);
        packA.addWerewolf(omegaMaleA);
        betaMaleA.setDominationRank(HierarchyRank.BETA);
        omegaMaleA.setDominationRank(HierarchyRank.OMEGA);

        alphaMaleB = new Werewolf("Ulric", Sex.MALE, 32);
        alphaMaleB.setDominationRank(HierarchyRank.ALPHA);
        alphaFemaleB = new Werewolf("Selene", Sex.FEMALE, 29);
        alphaFemaleB.setDominationRank(HierarchyRank.ALPHA);
        packB = new Pack("SouthernClan", new AlphaCouple(alphaMaleB, alphaFemaleB));

        gammaMaleB = new Werewolf("Kael", Sex.MALE, 24);
        packB.addWerewolf(gammaMaleB);
        gammaMaleB.setDominationRank(HierarchyRank.GAMMA);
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
     * Vérifie qu'un hurlement est entendu par tous, quels que soient la zone, le bâtiment, la colonie ou la meute, même par un solitaire.
     * Chaque personnage s'inscrit au canal dès sa création ; le hurlement ne dépend donc pas de l'endroit où il est.
     */
    @Test
    void testHowlsAreHeardFromAnywhereAcrossZonesBuildingsColoniesAndSolitaryWolves() {
        Zone northZone = new Zone("Frozen North");
        Place northValley = new Place("North Valley", 3);
        northZone.addPlace(northValley);
        Colony northColony = new Colony("North Colony");
        northColony.addPack(packA);
        northValley.addPack(packA);

        Zone southZone = new Zone("Deep South");
        Place southForest = new Place("South Forest", 3);
        southZone.addPlace(southForest);
        PostOffice remotePostOffice = new PostOffice(120f, 5);
        southForest.addBuilding(remotePostOffice);
        Colony southColony = new Colony("South Colony");
        southColony.addPack(packB);
        southForest.addPack(packB);

        PostmasterElf remoteElf = new PostmasterElf("Alabaster", Sex.MALE, 110);
        remoteElf.enterBuilding(remotePostOffice);

        Werewolf solitaryWolf = new Werewolf("LoneTracker", Sex.MALE, 27);

        // Émet un hurlement d'appartenance sans réponse de la meute rivale, pour voir exactement qui l'entend
        Howl initialHowl = alphaMaleA.howlPackAffiliation(1.0d);

        // La meute A a 4 membres : 1 premier hurlement + 3 réponses du clan = 4 hurlements en tout
        assertEquals(4, HowlChannel.getInstance().getHistory().size());

        // Un elfe éloigné, dans un bâtiment d'une autre zone, entend les 4 hurlements sans qu'ils s'ajoutent aux receivedEvents du bâtiment
        assertEquals(4, remoteElf.getHeardHowls().size());
        assertSame(initialHowl, remoteElf.getHeardHowls().get(0));
        assertTrue(remoteElf.getReceivedEvents().isEmpty());

        // Un loup-garou d'une meute rivale, dans une autre colonie et une autre zone, entend les 4 hurlements
        assertEquals(4, alphaMaleB.getHeardHowls().size());
        assertEquals("NorthernClan", alphaMaleB.getHeardHowls().get(0).getPackName());

        // Le loup-garou solitaire, hors de tout lieu et bâtiment, entend les 4 hurlements et ne hurle jamais d'appartenance
        assertEquals(4, solitaryWolf.getHeardHowls().size());
        assertTrue(solitaryWolf.getEmittedHowls().isEmpty());

        // L'émetteur n'entend que les 3 réponses des membres de son clan, pas son propre hurlement
        assertEquals(3, alphaMaleA.getHeardHowls().size());
    }

    /**
     * Vérifie qu'un hurlement d'appartenance fait répondre une seule fois chaque membre de la meute.
     * Une réponse est marquée {@code response = true} et on ne répond jamais à une réponse ; c'est ce qui empêche une boucle sans fin.
     */
    @Test
    void testPackAffiliationHowlTriggersAllClanMembersOnceWithoutRecursion() {
        Howl initialHowl = alphaMaleA.howlPackAffiliation(1.0d);

        assertFalse(initialHowl.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, initialHowl.getType());
        assertEquals("NorthernClan", initialHowl.getPackName());

        List<Howl> history = HowlChannel.getInstance().getHistory();
        // 1 premier hurlement + 3 membres du clan = 4 hurlements en tout (aucune relance en chaîne)
        assertEquals(4, history.size());

        assertEquals(1, alphaMaleA.getEmittedHowls().size());
        assertEquals(1, alphaFemaleA.getEmittedHowls().size());
        assertEquals(1, betaMaleA.getEmittedHowls().size());
        assertEquals(1, omegaMaleA.getEmittedHowls().size());

        for (int i = 1; i < history.size(); i++) {
            Howl response = history.get(i);
            assertEquals(Howl.Type.PACK_AFFILIATION, response.getType());
            assertEquals("NorthernClan", response.getPackName());
            assertTrue(response.isResponse());
        }
    }

    /**
     * Vérifie que les membres d'une autre meute peuvent répondre à un hurlement d'appartenance, sans réponses en chaîne.
     * La réponse des autres meutes dépend d'une probabilité ; le test la fixe pour obtenir toujours le même résultat.
     */
    @Test
    void testOtherPacksCanRespondToPackAffiliationHowlWithoutRecursion() {
        // Probabilité 0.0 <= chance par défaut de 0.5 -> les membres de la meute rivale répondent aussi une fois, sans réponses en chaîne
        alphaMaleA.howlPackAffiliation(0.0d);

        List<Howl> history = HowlChannel.getInstance().getHistory();
        // Meute A : 1 premier hurlement + 3 réponses du clan = 4
        // Meute B : 3 réponses rivales = 3
        // Total = 7 hurlements (pas de réaction en chaîne aux réponses de la meute B, ni quand la meute A entend la meute B)
        assertEquals(7, history.size());

        assertEquals(1, alphaMaleB.getEmittedHowls().size());
        assertEquals(1, alphaFemaleB.getEmittedHowls().size());
        assertEquals(1, gammaMaleB.getEmittedHowls().size());

        Howl rivalResponse = alphaMaleB.getEmittedHowls().get(0);
        assertEquals(Howl.Type.PACK_AFFILIATION, rivalResponse.getType());
        assertEquals("SouthernClan", rivalResponse.getPackName());
        assertTrue(rivalResponse.isResponse());

        // Répondre soi-même à un hurlement de réponse est refusé, pour éviter les réponses en chaîne
        assertThrows(IllegalArgumentException.class, () -> betaMaleA.respondToPackAffiliation(rivalResponse));
    }

    /**
     * Vérifie qu'un solitaire, ou un loup-garou sous forme humaine, ne peut pas hurler son appartenance à une meute.
     * {@code canHowl()} regarde la forme, et {@code howl()} regarde la meute, avant d'émettre quoi que ce soit.
     */
    @Test
    void testSolitaryOrHumanFormWerewolfCannotHowlPackAffiliation() {
        Werewolf solitary = new Werewolf("Ghost", Sex.MALE, 26);
        assertThrows(IllegalStateException.class, solitary::howlPackAffiliation);

        // Transforme betaMaleA en humain temporaire (probabilité 1.0 > chance de mort 0.3)
        betaMaleA.humanTransformation(1.0d);
        assertFalse(betaMaleA.canHowl());
        assertThrows(IllegalStateException.class, betaMaleA::howlPackAffiliation);

        // Un membre sous forme humaine ne répond pas quand la meute hurle
        alphaMaleA.howlPackAffiliation(1.0d);
        assertTrue(betaMaleA.getEmittedHowls().isEmpty());
        // Seulement alphaMaleA (premier hurlement) + alphaFemaleA + omegaMaleA = 3 hurlements
        assertEquals(3, HowlChannel.getInstance().getHistory().size());
    }

    /**
     * Vérifie qu'une domination réussie échange les rangs et que le dominé répond par un hurlement de soumission.
     * {@code howlDomination()} applique le résultat et fait répondre la cible dans la même méthode, pour que les deux restent liés.
     */
    @Test
    void testDominationHowlSuccessTriggersRankSwapAndAutomaticSubmissionHowl() {
        betaMaleA.setFactorImpetuousness(90f);
        alphaMaleA.setFactorImpetuousness(40f);
        float betaInitialDominance = betaMaleA.getDominanceFactor();
        float alphaInitialDominance = alphaMaleA.getDominanceFactor();

        Howl dominationHowl = betaMaleA.howlDomination(alphaMaleA, 1.0d);

        assertEquals(Howl.Type.DOMINATION, dominationHowl.getType());
        assertSame(alphaMaleA, dominationHowl.getTarget());
        assertFalse(dominationHowl.isResponse());

        // Domination réussie : betaMaleA a pris le rang ALPHA et est devenu le nouveau mâle alpha
        assertEquals(HierarchyRank.ALPHA, betaMaleA.getDominationRank());
        assertSame(betaMaleA, packA.getAlphaCouple().getMaleAlpha());
        assertEquals(betaInitialDominance + 1, betaMaleA.getDominanceFactor());
        assertEquals(alphaInitialDominance - 1, alphaMaleA.getDominanceFactor());

        // Le loup-garou dominé a répondu tout seul par un hurlement SUBMISSION
        List<Howl> history = HowlChannel.getInstance().getHistory();
        assertEquals(2, history.size());
        Howl submissionResponse = history.get(1);
        assertEquals(Howl.Type.SUBMISSION, submissionResponse.getType());
        assertSame(alphaMaleA, submissionResponse.getEmitter());
        assertSame(betaMaleA, submissionResponse.getTarget());
        assertTrue(submissionResponse.isResponse());
    }

    /**
     * Vérifie qu'une domination ratée provoque un hurlement d'agressivité, et que le mâle qui voulait devenir alpha peut partir.
     * La probabilité de départ est passée en paramètre, pour tester ce cas sans dépendre du hasard.
     */
    @Test
    void testFailedDominationHowlTriggersAggressionHowlAndProbabilisticSolitaryDispersion() {
        betaMaleA.setFactorImpetuousness(20f);
        alphaMaleA.setFactorImpetuousness(85f);
        betaMaleA.setSolitaryDispersionChance(0.5d);
        float betaInitialDominance = betaMaleA.getDominanceFactor();

        // Probabilité de départ 0.2 <= 0.5 -> le challenger qui a échoué part et devient solitaire
        betaMaleA.howlDomination(alphaMaleA, 0.2d);

        List<Howl> history = HowlChannel.getInstance().getHistory();
        assertEquals(2, history.size());

        Howl aggressionResponse = history.get(1);
        assertEquals(Howl.Type.AGGRESSION, aggressionResponse.getType());
        assertSame(alphaMaleA, aggressionResponse.getEmitter());
        assertSame(betaMaleA, aggressionResponse.getTarget());
        assertTrue(aggressionResponse.isResponse());

        assertEquals(betaInitialDominance - 1, betaMaleA.getDominanceFactor());
        assertTrue(betaMaleA.isSolitary());
        assertNull(betaMaleA.getDominationRank());
    }

    /**
     * Vérifie qu'on ne peut hurler sa soumission qu'en réponse à un hurlement de domination.
     * Chaque loup-garou garde la liste de ceux qui l'ont défié ; la soumission retire le défi de la liste, ou est refusée s'il n'y en a pas.
     */
    @Test
    void testSubmissionHowlRequiresPriorDominationHowl() {
        // Se soumettre sans hurlement de domination est interdit
        assertThrows(IllegalStateException.class, () -> omegaMaleA.howlSubmission(alphaMaleA));

        // Un défi de domination entre deux meutes laisse le choix de répondre soi-même par la soumission ou l'agressivité
        alphaMaleB.howlDomination(gammaMaleB.isSolitary() ? alphaMaleA : betaMaleA);
        Howl manualSubmission = betaMaleA.howlSubmission(alphaMaleB);

        assertEquals(Howl.Type.SUBMISSION, manualSubmission.getType());
        assertSame(betaMaleA, manualSubmission.getEmitter());
        assertSame(alphaMaleB, manualSubmission.getTarget());
        assertTrue(manualSubmission.isResponse());

        // Impossible de se soumettre une deuxième fois au même hurlement de domination, déjà répondu
        assertThrows(IllegalStateException.class, () -> betaMaleA.howlSubmission(alphaMaleB));
    }

    /**
     * Vérifie qu'on ne peut hurler d'agressivité que vers un oméga ou en réponse à une domination.
     * La même liste de défis sert ici, avec le rang de la cible ; les deux conditions sont vérifiées avant d'émettre.
     */
    @Test
    void testAggressionHowlAllowedTowardsOmegaOrInResponseToDominationOnly() {
        // Un hurlement d'agressivité direct vers un loup-garou oméga est permis
        Howl omegaAggression = betaMaleA.howlAggression(omegaMaleA);
        assertEquals(Howl.Type.AGGRESSION, omegaAggression.getType());
        assertSame(omegaMaleA, omegaAggression.getTarget());
        assertFalse(omegaAggression.isResponse());

        // Un hurlement d'agressivité direct vers un loup-garou qui n'est pas oméga, sans domination avant, est interdit
        assertThrows(IllegalArgumentException.class, () -> betaMaleA.howlAggression(alphaMaleA));

        // Après un hurlement de domination resté sans réponse (par exemple d'une autre meute), répondre par l'agressivité est permis
        gammaMaleB.howlDomination(betaMaleA);
        Howl responseAggression = betaMaleA.howlAggression(gammaMaleB);
        assertEquals(Howl.Type.AGGRESSION, responseAggression.getType());
        assertSame(gammaMaleB, responseAggression.getTarget());
        assertTrue(responseAggression.isResponse());
    }
}
