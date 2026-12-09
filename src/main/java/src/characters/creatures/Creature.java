package src.characters.creatures;

import src.buildings.Building;
import src.characters.Character;
import src.characters.humanoids.Humanoids;
import src.events.FuneralMeeting;
import src.modules.Food;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Creature extends Character {
    private static final double SLEEPING_TARGET_DEVOUR_PROBABILITY = 0.85d;
    private static final double AWAKE_TARGET_DEVOUR_PROBABILITY = 0.25d;

    public Creature(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    public boolean canDevour() {
        return !isSleeping();
    }

    /**
     * Returns the probability that this creature devours {@code victim}.
     * Sleeping humanoids are much more vulnerable than awake ones.
     */
    public double getDevourProbability(Humanoids victim) {
        if (victim == null || !victim.isAlive() || !canDevour()) {
            return 0.0d;
        }
        return victim.isSleeping()
                ? SLEEPING_TARGET_DEVOUR_PROBABILITY
                : AWAKE_TARGET_DEVOUR_PROBABILITY;
    }

    public void restoreHungerAfterDevouring() {
        eat(new Food("devoured humanoid", MAX_LEVEL));
    }

    /**
     * Triggers a unique {@link FuneralMeeting} where this creature devours {@code victim}.
     */
    public FuneralMeeting devour(Humanoids victim) {
        FuneralMeeting meeting = new FuneralMeeting(this, victim);
        meeting.execute();
        return meeting;
    }

    /**
     * Attempts to devour {@code victim} according to {@link #getDevourProbability(Humanoids)}.
     *
     * @param victim      the targeted humanoid
     * @param probability deterministic roll in [0.0, 1.0]
     * @return the executed {@link FuneralMeeting} if the attack succeeded, or {@code null} if the victim escaped
     */
    public FuneralMeeting attemptDevour(Humanoids victim, double probability) {
        if (probability < 0.0d || probability > 1.0d) {
            throw new IllegalArgumentException("Probability must be between 0.0 and 1.0");
        }
        if (victim == null) {
            throw new IllegalArgumentException("Humanoid victim cannot be null");
        }
        if (!victim.isAlive()) {
            throw new IllegalStateException("This humanoid is already dead");
        }
        if (!canDevour()) {
            throw new IllegalStateException("This creature is not in a state to devour a humanoid");
        }
        FuneralMeeting.validateSameLocation(this, victim);
        double chance = getDevourProbability(victim);
        if (chance > 0.0d && probability <= chance) {
            return devour(victim);
        }
        return null;
    }

    /**
     * Hunts a humanoid in this creature's current building, prioritizing sleeping humanoids first.
     */
    public FuneralMeeting triggerFuneralMeeting() {
        Building building = getCurrentBuilding();
        if (building == null) {
            throw new IllegalStateException("This creature must be in a building to hunt humanoids there");
        }
        List<Humanoids> candidates = findHumanoidTargetsIn(building);
        if (candidates.isEmpty()) {
            throw new IllegalStateException("No living humanoid is present in this building");
        }
        return devour(candidates.get(0));
    }

    /**
     * Probabilistic overload of {@link #triggerFuneralMeeting()} prioritizing sleeping humanoids first.
     */
    public FuneralMeeting triggerFuneralMeeting(double probability) {
        Building building = getCurrentBuilding();
        if (building == null) {
            throw new IllegalStateException("This creature must be in a building to hunt humanoids there");
        }
        List<Humanoids> candidates = findHumanoidTargetsIn(building);
        if (candidates.isEmpty()) {
            throw new IllegalStateException("No living humanoid is present in this building");
        }
        return attemptDevour(candidates.get(0), probability);
    }

    private List<Humanoids> findHumanoidTargetsIn(Building building) {
        List<Humanoids> targets = new ArrayList<>();
        for (Character occupant : building.getLstCharacters()) {
            if (occupant instanceof Humanoids humanoid && humanoid.isAlive() && !humanoid.hasHadFuneralMeeting()) {
                targets.add(humanoid);
            }
        }
        // Prioritize sleeping humanoids first ("surtout quand ils dorment")
        targets.sort(Comparator.comparing(Humanoids::isSleeping).reversed());
        return targets;
    }
}
