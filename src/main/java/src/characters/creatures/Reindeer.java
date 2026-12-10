package src.characters.creatures;

/**
 * Renne : créature sans activité qui lui soit propre.
 */
public final class Reindeer extends Creature {

    /**
     * Crée un renne.
     *
     * @param name le nom du renne
     * @param sex le sexe du renne
     * @param age l'âge du renne
     */
    public Reindeer(String name, Sex sex, int age) {
        super(name, sex, age);
    }
}
