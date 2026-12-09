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

class WerewolfHowlTest {

    private Pack packNorth;
    private Werewolf northMaleAlpha;
    private Werewolf northFemaleAlpha;
    private Werewolf northBeta;

    private Pack packSouth;
    private Werewolf southMaleAlpha;
    private Werewolf southFemaleAlpha;

    private Werewolf solitaryWolf;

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

        // Disable random responses from SouthPack by default unless explicitly tested
        southMaleAlpha.setOtherPackHowlResponseChance(0.0d);
        southFemaleAlpha.setOtherPackHowlResponseChance(0.0d);

        solitaryWolf = new Werewolf("Ghost", Sex.MALE, 25);
    }

    @AfterEach
    void tearDown() {
        HowlChannel.getInstance().reset();
    }

    @Test
    void testPackAffiliationHowlMakesAllPackMembersRespondOnceWithoutRecursion() {
        Howl initial = northMaleAlpha.howlPackAffiliation();

        assertFalse(initial.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, initial.getType());
        assertEquals("NorthPack", initial.getPackName());
        assertSame(northMaleAlpha, initial.getEmitter());

        // Emitter only emitted the initial howl (no recursive re-emission)
        assertEquals(1, northMaleAlpha.getEmittedHowls().size());

        // Every other member of NorthPack emitted exactly one response howl of the same type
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

        // Emitter heard both packmate responses, and total global history has 1 initial + 2 responses = 3
        assertEquals(2, northMaleAlpha.getHeardHowls().size());
        assertEquals(3, HowlChannel.getInstance().getHistory().size());
    }

    @Test
    void testOtherPackMembersCanRespondWithTheirOwnHowlWithoutRecursion() {
        southMaleAlpha.setOtherPackHowlResponseChance(1.0d);
        southFemaleAlpha.setOtherPackHowlResponseChance(0.0d);

        northMaleAlpha.howl(Howl.Type.PACK_AFFILIATION);

        // NorthPack members responded once each
        assertEquals(1, northMaleAlpha.getEmittedHowls().size());
        assertEquals(1, northFemaleAlpha.getEmittedHowls().size());
        assertEquals(1, northBeta.getEmittedHowls().size());

        // SouthPack male alpha (chance 1.0) responded with his own pack affiliation howl, without triggering recursion
        assertEquals(1, southMaleAlpha.getEmittedHowls().size());
        Howl southResponse = southMaleAlpha.getEmittedHowls().get(0);
        assertTrue(southResponse.isResponse());
        assertEquals(Howl.Type.PACK_AFFILIATION, southResponse.getType());
        assertEquals("SouthPack", southResponse.getPackName());
        assertSame(northMaleAlpha, southResponse.getTarget());

        // SouthPack female alpha (chance 0.0) did not respond even when hearing southResponse
        assertTrue(southFemaleAlpha.getEmittedHowls().isEmpty());

        List<Howl> history = HowlChannel.getInstance().getHistory();
        assertEquals(4, history.size());
    }

    @Test
    void testOtherPackResponseProbabilityThresholdIsRespected() {
        Howl initial = new Howl(Howl.Type.PACK_AFFILIATION, northMaleAlpha, null, false);
        southMaleAlpha.setOtherPackHowlResponseChance(0.5d);

        // Above threshold -> no response
        southMaleAlpha.onHowlHeard(initial, 0.8d);
        assertTrue(southMaleAlpha.getEmittedHowls().isEmpty());

        // Within threshold -> responds once
        southMaleAlpha.onHowlHeard(initial, 0.3d);
        assertEquals(1, southMaleAlpha.getEmittedHowls().size());
        assertTrue(southMaleAlpha.getEmittedHowls().get(0).isResponse());
        assertEquals("SouthPack", southMaleAlpha.getEmittedHowls().get(0).getPackName());
    }

    @Test
    void testSolitaryWolfCannotEmitPackAffiliationAndDoesNotRespond() {
        assertThrows(IllegalStateException.class, () -> solitaryWolf.howl(Howl.Type.PACK_AFFILIATION));
        assertThrows(IllegalStateException.class, () -> solitaryWolf.howlPackAffiliation());

        northMaleAlpha.howlPackAffiliation();

        // Solitary wolf hears all howls on the global channel but never responds
        assertTrue(solitaryWolf.getEmittedHowls().isEmpty());
        assertEquals(3, solitaryWolf.getHeardHowls().size());
    }

    @Test
    void testHumanFormOrDeadWerewolfCannotHowlAndDoesNotRespond() {
        northBeta.humanTransformation(1.0d); // temporary human
        assertFalse(northBeta.canHowl());
        assertThrows(IllegalStateException.class, () -> northBeta.howlPackAffiliation());

        southFemaleAlpha.humanTransformation(0.0d); // dead / definitive human
        assertFalse(southFemaleAlpha.isAlive());
        assertFalse(southFemaleAlpha.canHowl());
        assertThrows(IllegalStateException.class, () -> southFemaleAlpha.howl(Howl.Type.AGGRESSION));

        northMaleAlpha.howlPackAffiliation();

        assertTrue(northBeta.getEmittedHowls().isEmpty());
        assertTrue(southFemaleAlpha.getEmittedHowls().isEmpty());
        assertEquals(1, northFemaleAlpha.getEmittedHowls().size());
    }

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
