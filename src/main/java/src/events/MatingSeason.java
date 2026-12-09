package src.events;

import src.characters.Character;
import src.characters.creatures.Werewolf;

/**
 * Mating season event ("saison des amours").
 * Only during this season can werewolves mate and reproduce.
 */
public class MatingSeason extends Event {
    private final boolean active;

    public MatingSeason() {
        this(true);
    }

    public MatingSeason(boolean active) {
        super("Mating season");
        this.active = active;
    }

    public static MatingSeason start() {
        return new MatingSeason(true);
    }

    public static MatingSeason end() {
        return new MatingSeason(false);
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String getDescription() {
        return active
                ? "The mating season has begun: werewolves can now mate"
                : "The mating season has ended: werewolves can no longer mate";
    }

    @Override
    public void onPerceivedBy(Character character) {
        if (character instanceof Werewolf werewolf) {
            werewolf.setInMatingSeason(active);
            if (werewolf.getPack() != null) {
                werewolf.getPack().setMatingSeason(active);
            }
        }
    }
}
