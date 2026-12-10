package src.events;

import src.characters.Character;
import src.characters.humanoids.Humanoids;

/**
 * Rencontre funèbre organisée en mémoire d'un personnage.
 */
public class FuneralMeeting extends Event {

    /**
     * Magie perdue par chaque humanoïde qui assiste à la rencontre funèbre.
     */
    public static final int MAGIC_LOSS = 5;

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

    /**
     * Un humanoïde qui assiste à la rencontre funèbre perd beaucoup de magie de Noël. Les créatures ne sont pas touchées.
     *
     * @param character le personnage qui perçoit la rencontre funèbre
     */
    @Override
    public void onPerceivedBy(Character character) {
        if (character instanceof Humanoids && character != deceased) {
            character.setMagicIndicator(character.getMagicIndicator() - MAGIC_LOSS);
        }
    }
}
