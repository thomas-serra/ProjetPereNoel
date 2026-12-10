package src.events;

import src.characters.Character;

/**
 * Rencontre funèbre organisée en mémoire d'un personnage.
 */
public class FuneralMeeting extends Event {

    /**
     * Le personnage décédé.
     */
    private final Character deceased;

    /**
     * Crée une rencontre funèbre.
     *
     * @param deceased le personnage décédé
     * @throws IllegalArgumentException si le personnage est null
     */
    public FuneralMeeting(Character deceased) {
        super("Funeral meeting");
        if (deceased == null)
            throw new IllegalArgumentException("A funeral meeting needs a deceased character");
        this.deceased = deceased;
    }

    /**
     * Donne le personnage décédé.
     *
     * @return le personnage décédé
     */
    public Character getDeceased() {
        return deceased;
    }

    /**
     * Décrit la rencontre funèbre.
     *
     * @return une phrase qui nomme le personnage décédé
     */
    @Override
    public String getDescription() {
        return "A funeral meeting will be held in memory of " + deceased.getName();
    }
}
