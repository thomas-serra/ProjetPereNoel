package src.buildings;

import src.modules.Food;
import src.characters.Character;
import java.util.Iterator;
import java.util.List;

/**
 * Confiserie : lieu où tous les personnages peuvent se restaurer.
 */
public class Confectionery extends Building{

    /**
     * Crée une confiserie.
     *
     * @param surface la superficie de la confiserie
     * @param capacity le nombre maximal de personnages
     */
    public Confectionery(float surface, int capacity) {
        super(surface, capacity);
    }

    // TODO : ajouter des observateurs pour le repos

    /**
     * Fait manger une nourriture à un personnage, s'il est dans la confiserie.
     *
     * @param c le personnage qui mange
     * @param food la nourriture à manger
     */
    public void restore(Character c, Food food) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(c)) c.eat(food);
        }
    }

    /**
     * Fait manger un biscuit aux personnages présents dans la confiserie.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            restore(c, Food.COOKIE);
        }
    }
}
