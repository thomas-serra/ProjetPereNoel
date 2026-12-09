package src.events;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.humanoids.Humanoids;

/**
 * A prank played in a building.
 * Pranks exist in unlimited quantities and do not need to be stored.
 * When perceived by a humanoid who is not at work, their Christmas magic increases slightly;
 * when perceived by a creature, their Christmas magic decreases slightly.
 */
public class Prank extends Event {

    public enum Type {
        MAGIC_MILK("Magic milk"),
        SOUP_DOWN("Soup down"),
        TOILET_PAPER_ROLLS("Rolled toilet paper"),
        RESTLESS_EYES("Wiggling eyes"),
        ZIPLINE("Zipline"),
        WHOOPEE_CUSHION("Whoopee cushion"),
        FAKE_SNOW_TRAP("Fake snow trap"),
        GLITTER_BOMB("Glitter bomb"),
        UPSIDE_DOWN_GIFTS("Upside-down gifts");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Type type;
    private final String prankName;
    private final Character author;

    public Prank(String prankName) {
        this(null, prankName, null);
    }

    public Prank(String prankName, Character author) {
        this(null, prankName, author);
    }

    public Prank(Type type) {
        this(type, null);
    }

    public Prank(Type type, Character author) {
        this(requireNonNullType(type), type.getLabel(), author);
    }

    private Prank(Type type, String prankName, Character author) {
        super("Prank");
        if (prankName == null || prankName.isBlank()) {
            throw new IllegalArgumentException("Prank name cannot be null or blank");
        }
        this.type = type;
        this.prankName = prankName;
        this.author = author;
    }

    private static Type requireNonNullType(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Prank type cannot be null");
        }
        return type;
    }

    public Type getType() {
        return type;
    }

    public String getPrankName() {
        return prankName;
    }

    public Character getAuthor() {
        return author;
    }

    @Override
    public String getDescription() {
        return "A prank is about to be played: " + prankName;
    }

    @Override
    public void onPerceivedBy(Character character) {
        if (character == null || character == author) {
            return;
        }
        if (character instanceof Humanoids humanoid) {
            if (!humanoid.isWorking()) {
                humanoid.increaseMagicLevel();
            }
        } else if (character instanceof Creature creature) {
            creature.decreaseMagicIndicator();
        }
    }
}
