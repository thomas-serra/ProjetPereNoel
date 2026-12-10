package src.buildings;

import src.characters.Character;
import src.characters.actions.FantasticBeing;
import java.util.Iterator;
import java.util.List;

/**
 * École de magie : lieu où les êtres fantastiques peuvent se comporter librement en êtres fantastiques.
 */
public class MagicSchool extends Building{

    /**
     * Crée une école de magie.
     *
     * @param surface la superficie de l'école
     * @param capacity le nombre maximal de personnages
     */
    public MagicSchool(float surface, int capacity) {
        super(surface, capacity);
    }

    /**
     * Fait se comporter un personnage en être fantastique, s'il en est un et s'il est dans l'école.
     *
     * @param c le personnage concerné
     */
    public void doFantasticThings(Character c) {
        if (c instanceof FantasticBeing being) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) being.doFantasticThings();
            }
        }
    }

    /**
     * Fait se comporter en êtres fantastiques les êtres fantastiques présents dans l'école.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            doFantasticThings(c);
        }
    }
}
