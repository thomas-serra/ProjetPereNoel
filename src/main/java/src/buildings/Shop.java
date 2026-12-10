package src.buildings;

import src.characters.Character;
import src.characters.actions.HaveFun;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;
import src.characters.humanoids.VisitingChild;

/**
 * Boutique de jouets : lieu de divertissement, interdit aux créatures.
 */
public class Shop extends Building {

    /**
     * Crée une boutique de jouets.
     *
     * @param surface la superficie de la boutique
     * @param capacity le nombre maximal de personnages
     */
    public Shop(float surface, int capacity) {
        super(surface, capacity);
    }

    /**
     * Accueille un personnage, sauf si c'est une créature.
     *
     * @param c le personnage à accueillir
     * @throws IllegalArgumentException si le personnage est une créature ou ne peut pas être accueilli
     */
    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Creature)
            throw new IllegalArgumentException("Creatures are not allowed to enter the shop");
        super.welcomeCharacter(c);
    }

    /**
     * Fait se divertir un personnage, s'il sait se divertir et s'il est dans la boutique.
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

    /**
     * Fait se divertir les personnages présents dans la boutique.
     * Les enfants visiteurs se divertissent déjà dans tous les bâtiments : on ne les fait pas se divertir deux fois.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            if (!(c instanceof VisitingChild)) {
                haveFun(c);
            }
        }
    }
}
