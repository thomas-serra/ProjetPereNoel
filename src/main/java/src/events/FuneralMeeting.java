package src.events;

import src.characters.Character;

/**
 * A funeral meeting held in memory of a character.
 */
public class FuneralMeeting extends Event {
    private final Character deceased;

    public FuneralMeeting(Character deceased) {
        super("Funeral meeting");
        if (deceased == null)
            throw new IllegalArgumentException("A funeral meeting needs a deceased character");
        this.deceased = deceased;
    }

    public Character getDeceased() {
        return deceased;
    }

    @Override
    public String getDescription() {
        return "A funeral meeting will be held in memory of " + deceased.getName();
    }
}