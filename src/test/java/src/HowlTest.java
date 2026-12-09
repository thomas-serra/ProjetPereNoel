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

    @AfterEach
    void tearDown() {
        HowlChannel.getInstance().reset();
    }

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

        // Emit pack affiliation howl without rival pack response so we can inspect exact listeners
        Howl initialHowl = alphaMaleA.howlPackAffiliation(1.0d);

        // Pack A has 4 members: 1 initial howl + 3 clan responses = 4 howls total
        assertEquals(4, HowlChannel.getInstance().getHistory().size());

        // Remote elf inside a building in another zone hears all 4 howls without polluting building receivedEvents
        assertEquals(4, remoteElf.getHeardHowls().size());
        assertSame(initialHowl, remoteElf.getHeardHowls().get(0));
        assertTrue(remoteElf.getReceivedEvents().isEmpty());

        // Rival pack werewolf in another colony and zone hears all 4 howls
        assertEquals(4, alphaMaleB.getHeardHowls().size());
        assertEquals("NorthernClan", alphaMaleB.getHeardHowls().get(0).getPackName());

        // Solitary werewolf outside any place/building hears all 4 howls and never emits pack affiliation
        assertEquals(4, solitaryWolf.getHeardHowls().size());
        assertTrue(solitaryWolf.getEmittedHowls().isEmpty());

        // Emitter itself only hears the 3 responses from its clanmates, not its own howl
        assertEquals(3, alphaMaleA.getHeardHowls().size());
    }

    @Test
    void testPackAffiliationHowlTriggersAllClanMembersOnceWithoutRecursion() {
        Howl initialHowl = alphaMaleA.howlPackAffiliation(1.0d);

        assertFalse(initialHowl.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, initialHowl.getType());
        assertEquals("NorthernClan", initialHowl.getPackName());

        List<Howl> history = HowlChannel.getInstance().getHistory();
        // 1 initial + 3 clanmates = 4 total howls (strictly no recursive re-triggering)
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

    @Test
    void testOtherPacksCanRespondToPackAffiliationHowlWithoutRecursion() {
        // Probability 0.0 <= default 0.5 chance -> rival pack members also respond once without recursion
        alphaMaleA.howlPackAffiliation(0.0d);

        List<Howl> history = HowlChannel.getInstance().getHistory();
        // Pack A: 1 initial + 3 clan responses = 4
        // Pack B: 3 rival responses = 3
        // Total = 7 howls (no secondary chain reaction from Pack B's responses or Pack A hearing Pack B)
        assertEquals(7, history.size());

        assertEquals(1, alphaMaleB.getEmittedHowls().size());
        assertEquals(1, alphaFemaleB.getEmittedHowls().size());
        assertEquals(1, gammaMaleB.getEmittedHowls().size());

        Howl rivalResponse = alphaMaleB.getEmittedHowls().get(0);
        assertEquals(Howl.Type.PACK_AFFILIATION, rivalResponse.getType());
        assertEquals("SouthernClan", rivalResponse.getPackName());
        assertTrue(rivalResponse.isResponse());

        // Attempting to manually respond to a response howl is rejected to prevent recursion
        assertThrows(IllegalArgumentException.class, () -> betaMaleA.respondToPackAffiliation(rivalResponse));
    }

    @Test
    void testSolitaryOrHumanFormWerewolfCannotHowlPackAffiliation() {
        Werewolf solitary = new Werewolf("Ghost", Sex.MALE, 26);
        assertThrows(IllegalStateException.class, solitary::howlPackAffiliation);

        // Turn betaMaleA into temporary human (probability 1.0 > 0.3 death chance)
        betaMaleA.humanTransformation(1.0d);
        assertFalse(betaMaleA.canHowl());
        assertThrows(IllegalStateException.class, betaMaleA::howlPackAffiliation);

        // Human-form member does not howl back when pack howls
        alphaMaleA.howlPackAffiliation(1.0d);
        assertTrue(betaMaleA.getEmittedHowls().isEmpty());
        // Only alphaMaleA (initial) + alphaFemaleA + omegaMaleA = 3 howls
        assertEquals(3, HowlChannel.getInstance().getHistory().size());
    }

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

        // Domination succeeded: betaMaleA took ALPHA rank and became new male alpha
        assertEquals(HierarchyRank.ALPHA, betaMaleA.getDominationRank());
        assertSame(betaMaleA, packA.getAlphaCouple().getMaleAlpha());
        assertEquals(betaInitialDominance + 1, betaMaleA.getDominanceFactor());
        assertEquals(alphaInitialDominance - 1, alphaMaleA.getDominanceFactor());

        // Dominated werewolf automatically responded with a SUBMISSION howl
        List<Howl> history = HowlChannel.getInstance().getHistory();
        assertEquals(2, history.size());
        Howl submissionResponse = history.get(1);
        assertEquals(Howl.Type.SUBMISSION, submissionResponse.getType());
        assertSame(alphaMaleA, submissionResponse.getEmitter());
        assertSame(betaMaleA, submissionResponse.getTarget());
        assertTrue(submissionResponse.isResponse());
    }

    @Test
    void testFailedDominationHowlTriggersAggressionHowlAndProbabilisticSolitaryDispersion() {
        betaMaleA.setFactorImpetuousness(20f);
        alphaMaleA.setFactorImpetuousness(85f);
        betaMaleA.setSolitaryDispersionChance(0.5d);
        float betaInitialDominance = betaMaleA.getDominanceFactor();

        // Dispersion probability 0.2 <= 0.5 -> failed challenger disperses and becomes solitary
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

    @Test
    void testSubmissionHowlRequiresPriorDominationHowl() {
        // Spontaneous submission without a domination howl is forbidden
        assertThrows(IllegalStateException.class, () -> omegaMaleA.howlSubmission(alphaMaleA));

        // Cross-pack domination challenge leaves decision open for manual submission or aggression response
        alphaMaleB.howlDomination(gammaMaleB.isSolitary() ? alphaMaleA : betaMaleA);
        Howl manualSubmission = betaMaleA.howlSubmission(alphaMaleB);

        assertEquals(Howl.Type.SUBMISSION, manualSubmission.getType());
        assertSame(betaMaleA, manualSubmission.getEmitter());
        assertSame(alphaMaleB, manualSubmission.getTarget());
        assertTrue(manualSubmission.isResponse());

        // Cannot submit a second time to the same already-answered domination howl
        assertThrows(IllegalStateException.class, () -> betaMaleA.howlSubmission(alphaMaleB));
    }

    @Test
    void testAggressionHowlAllowedTowardsOmegaOrInResponseToDominationOnly() {
        // Direct aggression howl towards an omega werewolf is allowed
        Howl omegaAggression = betaMaleA.howlAggression(omegaMaleA);
        assertEquals(Howl.Type.AGGRESSION, omegaAggression.getType());
        assertSame(omegaMaleA, omegaAggression.getTarget());
        assertFalse(omegaAggression.isResponse());

        // Direct aggression howl towards a non-omega werewolf without prior domination is forbidden
        assertThrows(IllegalArgumentException.class, () -> betaMaleA.howlAggression(alphaMaleA));

        // After receiving an unanswered domination howl (e.g., from another pack), aggression response is allowed
        gammaMaleB.howlDomination(betaMaleA);
        Howl responseAggression = betaMaleA.howlAggression(gammaMaleB);
        assertEquals(Howl.Type.AGGRESSION, responseAggression.getType());
        assertSame(gammaMaleB, responseAggression.getTarget());
        assertTrue(responseAggression.isResponse());
    }
}
