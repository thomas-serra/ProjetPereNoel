package src.events;

import src.characters.Character;
import src.characters.creatures.Werewolf;

/**
 * Événement de la saison des amours.
 * C'est seulement pendant cette saison que les loups-garous peuvent s'accoupler et se reproduire.
 */
public class MatingSeason extends Event {

    /**
     * Vrai si l'événement ouvre la saison, faux s'il la ferme.
     */
    private final boolean active;

    /**
     * Crée un événement qui ouvre la saison des amours.
     */
    public MatingSeason() {
        this(true);
    }

    /**
     * Crée un événement qui ouvre ou ferme la saison des amours.
     *
     * @param active vrai pour ouvrir la saison, faux pour la fermer
     */
    public MatingSeason(boolean active) {
        super("Mating season");
        this.active = active;
    }

    /**
     * Crée un événement qui ouvre la saison des amours.
     *
     * @return l'événement
     */
    public static MatingSeason start() {
        return new MatingSeason(true);
    }

    /**
     * Crée un événement qui ferme la saison des amours.
     *
     * @return l'événement
     */
    public static MatingSeason end() {
        return new MatingSeason(false);
    }

    /**
     * Indique si l'événement ouvre la saison.
     *
     * @return vrai si la saison commence, faux si elle se termine
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Indique si la saison commence ou se termine.
     *
     * @return la description
     */
    @Override
    public String getDescription() {
        return active
                ? "The mating season has begun: werewolves can now mate"
                : "The mating season has ended: werewolves can no longer mate";
    }

    /**
     * Un loup-garou qui perçoit l'événement entre dans la saison des amours ou en sort, avec sa meute.
     *
     * @param character le personnage qui perçoit l'événement
     */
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
