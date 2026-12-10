package src.characters.actions;

/**
 * Personnage qui peut travailler : lutins, elfes postiers et fées de Noël.
 * C'est une activité qui leur est propre et qui augmente leur magie de Noël.
 */
public interface Work {

    /**
     * Travaille.
     */
    public abstract void toWork();
}
