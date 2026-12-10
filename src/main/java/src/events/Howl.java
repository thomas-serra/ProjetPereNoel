package src.events;

import src.characters.creatures.Werewolf;

/**
 * Hurlement émis par un {@link Werewolf} sous forme de loup.
 * Les hurlements peuvent être entendus de n'importe où dans le monde.
 */
public class Howl extends Event {

    /**
     * Les sortes de hurlements qu'un loup-garou peut émettre.
     */
    public enum Type {
        /**
         * Hurlement qui montre l'appartenance du loup-garou à sa meute.
         */
        PACK_AFFILIATION,
        /**
         * Hurlement émis quand un loup-garou tente d'en dominer un autre.
         */
        DOMINATION,
        /**
         * Hurlement émis par un loup-garou qui se soumet.
         */
        SUBMISSION,
        /**
         * Hurlement émis par un loup-garou agressif.
         */
        AGGRESSION
    }

    /**
     * Sorte de hurlement.
     */
    private final Type type;

    /**
     * Loup-garou qui hurle.
     */
    private final Werewolf emitter;

    /**
     * Nom de la meute de l'émetteur au moment du hurlement, ou null s'il est solitaire.
     */
    private final String packName;

    /**
     * Loup-garou visé par le hurlement, ou null si le hurlement ne vise personne.
     */
    private final Werewolf target;

    /**
     * Vrai si le hurlement répond à un autre hurlement.
     */
    private final boolean response;

    /**
     * Crée un hurlement.
     *
     * @param type la sorte de hurlement
     * @param emitter le loup-garou qui hurle
     * @param target le loup-garou visé, ou null
     * @param response vrai si le hurlement répond à un autre hurlement
     * @throws IllegalArgumentException si la sorte ou l'émetteur est null
     */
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

    /**
     * Vérifie que la sorte de hurlement est donnée.
     *
     * @param type la sorte de hurlement
     * @return la même sorte de hurlement
     * @throws IllegalArgumentException si la sorte est null
     */
    private static Type validateType(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Howl type cannot be null");
        }
        return type;
    }

    /**
     * Donne la sorte de hurlement.
     *
     * @return la sorte de hurlement
     */
    public Type getType() {
        return type;
    }

    /**
     * Donne le loup-garou qui hurle.
     *
     * @return l'émetteur
     */
    public Werewolf getEmitter() {
        return emitter;
    }

    /**
     * Donne le nom de la meute de l'émetteur.
     *
     * @return le nom de la meute, ou null si l'émetteur est solitaire
     */
    public String getPackName() {
        return packName;
    }

    /**
     * Donne le loup-garou visé par le hurlement.
     *
     * @return la cible, ou null
     */
    public Werewolf getTarget() {
        return target;
    }

    /**
     * Indique si le hurlement répond à un autre hurlement.
     *
     * @return vrai pour une réponse
     */
    public boolean isResponse() {
        return response;
    }

    /**
     * Décrit le hurlement : qui hurle, sa meute, son rang, la sorte de hurlement et sa cible.
     *
     * @return la description
     */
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
