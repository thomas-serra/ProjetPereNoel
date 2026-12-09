package src.events;

import src.buildings.Building;
import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.Humanoids;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A unique fatal encounter ("rencontre funèbre") or funeral memorial event.
 * During a funeral meeting encounter, a creature (especially a werewolf) devours a humanoid
 * (especially when sleeping). If awake humanoids witness the scene, Christmas magic drops drastically.
 */
public class FuneralMeeting extends Event {
    private final Creature predator;
    private final Character deceased;
    private final boolean victimWasSleeping;
    private boolean occurred = false;
    private boolean announcing = false;
    private final List<Humanoids> witnesses = new ArrayList<>();
    private int totalMagicLoss = 0;

    /**
     * Memorial constructor for a deceased character.
     * Enforces uniqueness: a character can only have a single funeral meeting.
     */
    public FuneralMeeting(Character deceased) {
        super("Funeral meeting");
        if (deceased == null) {
            throw new IllegalArgumentException("A funeral meeting needs a deceased character");
        }
        if (deceased.hasHadFuneralMeeting()) {
            throw new IllegalStateException(
                    "A funeral meeting is a unique encounter and has already occurred for " + deceased.getName()
            );
        }
        deceased.markFuneralMeeting();
        this.predator = null;
        this.deceased = deceased;
        this.victimWasSleeping = deceased.isSleeping();
    }

    /**
     * Unique fatal encounter constructor where {@code predator} devours {@code victim}.
     */
    public FuneralMeeting(Creature predator, Humanoids victim) {
        super("Funeral meeting");
        if (predator == null) {
            throw new IllegalArgumentException("A funeral meeting encounter requires a creature predator");
        }
        if (victim == null) {
            throw new IllegalArgumentException("A funeral meeting needs a deceased character");
        }
        if (!victim.isAlive()) {
            throw new IllegalStateException(victim.getName() + " is already dead");
        }
        if (!predator.canDevour()) {
            throw new IllegalStateException(predator.getName() + " is not in a state to devour a humanoid");
        }
        validateSameLocation(predator, victim);
        if (victim.hasHadFuneralMeeting()) {
            throw new IllegalStateException(
                    "A funeral meeting is a unique encounter and has already occurred for " + victim.getName()
            );
        }
        victim.markFuneralMeeting();
        this.predator = predator;
        this.deceased = victim;
        this.victimWasSleeping = victim.isSleeping();
    }

    public static void validateSameLocation(Creature predator, Humanoids victim) {
        if (predator.getCurrentBuilding() != null || victim.getCurrentBuilding() != null) {
            if (predator.getCurrentBuilding() == null || predator.getCurrentBuilding() != victim.getCurrentBuilding()) {
                throw new IllegalStateException(
                        "The creature and the humanoid must be at the same building for a funeral meeting"
                );
            }
            return;
        }
        if (predator.getX() != victim.getX() || predator.getY() != victim.getY()) {
            throw new IllegalStateException(
                    "The creature and the humanoid must be at the same coordinates for a funeral meeting"
            );
        }
    }

    /**
     * Triggers a unique funeral meeting in {@code building}, prioritizing {@link Werewolf} predators first
     * and sleeping {@link Humanoids} victims first.
     */
    public static FuneralMeeting triggerIn(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        List<Creature> predators = findPredatorsIn(building);
        if (predators.isEmpty()) {
            throw new IllegalStateException("No creature capable of devouring is present in this building");
        }
        return predators.get(0).triggerFuneralMeeting();
    }

    /**
     * Probabilistic overload of {@link #triggerIn(Building)} prioritizing {@link Werewolf} predators first
     * and sleeping {@link Humanoids} victims first.
     */
    public static FuneralMeeting triggerIn(Building building, double probability) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        List<Creature> predators = findPredatorsIn(building);
        if (predators.isEmpty()) {
            throw new IllegalStateException("No creature capable of devouring is present in this building");
        }
        return predators.get(0).triggerFuneralMeeting(probability);
    }

    private static List<Creature> findPredatorsIn(Building building) {
        List<Creature> predators = new ArrayList<>();
        for (Character occupant : building.getLstCharacters()) {
            if (occupant instanceof Creature creature && creature.canDevour()) {
                predators.add(creature);
            }
        }
        // Prioritize werewolves in particular ("en particulier les lycanthropes")
        predators.sort(Comparator.comparing((Creature c) -> c instanceof Werewolf).reversed());
        return predators;
    }

    /**
     * Executes this unique funeral meeting encounter if not yet executed.
     *
     * @throws IllegalStateException if this unique encounter has already taken place
     */
    public void execute() {
        if (occurred) {
            throw new IllegalStateException("A funeral meeting is a unique encounter and cannot occur more than once");
        }
        if (predator != null && deceased instanceof Humanoids victim) {
            validateSameLocation(predator, victim);
            Building location = victim.getCurrentBuilding();
            this.occurred = true;

            victim.beDevouredBy(predator);
            predator.restoreHungerAfterDevouring();

            if (location != null && !announcing) {
                announcing = true;
                try {
                    location.announceEvent(this);
                } finally {
                    announcing = false;
                }
            }
        } else {
            this.occurred = true;
        }
    }

    public void prepareForAnnouncementIn(Building building) {
        if (announcing) {
            return;
        }
        if (occurred) {
            throw new IllegalStateException("A funeral meeting is a unique encounter and cannot occur more than once");
        }
        if (predator != null && deceased instanceof Humanoids victim) {
            if (victim.getCurrentBuilding() != building || predator.getCurrentBuilding() != building) {
                throw new IllegalStateException("Funeral meeting must be announced in the building where it occurs");
            }
            announcing = true;
            try {
                this.occurred = true;
                victim.beDevouredBy(predator);
                predator.restoreHungerAfterDevouring();
            } finally {
                announcing = false;
            }
        } else {
            this.occurred = true;
        }
    }

    @Override
    public void onPerceivedBy(Character character) {
        if (predator == null || character == null || character == predator || character == deceased) {
            return;
        }
        if (character instanceof Humanoids witness && witness.isAlive() && !witness.isSleeping()) {
            witnesses.add(witness);
            int before = Character.getTotalMagic();
            witness.decreaseMagicDrastically();
            totalMagicLoss += Math.max(0, before - Character.getTotalMagic());
        }
    }

    public Creature getPredator() {
        return predator;
    }

    public Character getDeceased() {
        return deceased;
    }

    public boolean wasVictimSleeping() {
        return victimWasSleeping;
    }

    public boolean hasOccurred() {
        return occurred;
    }

    public List<Humanoids> getWitnesses() {
        return Collections.unmodifiableList(witnesses);
    }

    public int getTotalMagicLoss() {
        return totalMagicLoss;
    }

    @Override
    public String getDescription() {
        if (predator == null) {
            return "A funeral meeting will be held in memory of " + deceased.getName();
        }
        return deceased.getName()
                + (victimWasSleeping ? " (asleep)" : "")
                + " was devoured by "
                + predator.getName()
                + " during a unique funeral meeting";
    }
}