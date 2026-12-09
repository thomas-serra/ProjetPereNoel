package src.events;

import src.characters.creatures.Werewolf;

/**
 * Global howl event emitted by a {@link Werewolf} in wolf form.
 * Howls can be heard from anywhere in the world.
 */
public class Howl extends Event {

    public enum Type {
        PACK_AFFILIATION,
        DOMINATION,
        SUBMISSION,
        AGGRESSION
    }

    private final Type type;
    private final Werewolf emitter;
    private final String packName;
    private final Werewolf target;
    private final boolean response;

    public Howl(Type type, Werewolf emitter, Werewolf target, boolean response) {
        super("Howl (" + validateType(type).name() + ")");
        if (emitter == null) {
            throw new IllegalArgumentException("Howl emitter cannot be null");
        }
        this.type = type;
        this.emitter = emitter;
        this.packName = emitter.getPack() != null ? emitter.getPack().getPackName() : null;
        this.target = target;
        this.response = response;
    }

    private static Type validateType(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Howl type cannot be null");
        }
        return type;
    }

    public Type getType() {
        return type;
    }

    public Werewolf getEmitter() {
        return emitter;
    }

    public String getPackName() {
        return packName;
    }

    public Werewolf getTarget() {
        return target;
    }

    public boolean isResponse() {
        return response;
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(emitter.getName())
                .append(" [pack=")
                .append(packName != null ? packName : "solitary")
                .append(", rank=")
                .append(emitter.getDominationRank() != null ? emitter.getDominationRank().getValue() : "none")
                .append("] howls ")
                .append(type.name());
        if (target != null) {
            sb.append(" towards ").append(target.getName());
        }
        if (response) {
            sb.append(" (response)");
        }
        return sb.toString();
    }
}
