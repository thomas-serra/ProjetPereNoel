package src.events;

import src.characters.Character;

/**
 * Something that is going to happen in a building.
 * Buildings announce events to the characters subscribed to them.
 */
public abstract class Event {
    private final String name;

    protected Event(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name cannot be null or blank");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /**
     * @return a sentence explaining what is going to happen
     */
    public abstract String getDescription();

    /**
     * Effect triggered when a subscribed character perceives this event.
     * Subclasses can override this hook to modify the perceiving character's state.
     *
     * @param character the character perceiving the event
     */
    public void onPerceivedBy(Character character) {
        // No default effect
    }

    @Override
    public String toString() {
        return name + ": " + getDescription();
    }
}