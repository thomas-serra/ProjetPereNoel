package src.characters.actions;

/**
 * Personnage qui peut se comporter en être fantastique : lutins, fées de Noël, loups-garous,
 * bonshommes de neige vivants et esprits du Nord. C'est une activité qui leur est propre et qui augmente leur magie de Noël.
 */
public interface FantasticBeing  {

    /**
     * Se comporte en être fantastique.
     */
    public abstract void doFantasticThings();
}
