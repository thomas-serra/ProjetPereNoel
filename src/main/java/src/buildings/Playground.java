package src.buildings;

import src.characters.Character;
import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import java.util.Iterator;
import java.util.List;

/**
 * Aire de jeux : lieu de divertissement ouvert, où les êtres fantastiques peuvent aussi se comporter librement.
 * Elle se salit vite, elle a donc besoin d'un entretien fréquent.
 */
public class Playground extends Building {

    /**
     * Crée une aire de jeux, ouverte.
     *
     * @param surface la superficie de l'aire de jeux
     * @param capacity le nombre maximal de personnages
     */
    public Playground(float surface, int capacity) {
        super(surface, capacity);
        open();
    }

    /**
     * Fait se comporter un personnage en être fantastique, s'il en est un et s'il est dans l'aire de jeux.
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
     * Donne la baisse de propreté à chaque dégradation : 5, car l'aire de jeux se salit vite.
     *
     * @return la baisse de propreté
     */
    @Override
    protected int getDegradationRate() {
        return 5;
    }

    /**
     * Fait se divertir un personnage, s'il sait se divertir et s'il est dans l'aire de jeux.
     *
     * @param c le personnage concerné
     */
    public void haveFun(Character c) {
        if (c instanceof HaveFun funLover) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) funLover.toHaveFun();
            }
        }
    }
}
