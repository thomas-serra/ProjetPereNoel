package src.buildings;

import src.characters.Character;
import src.characters.humanoids.Humanoids;
import java.util.Iterator;
import java.util.List;

/**
 * Chalet dortoir : lieu où les humanoïdes se reposent. Il n'est pas mixte : il n'accueille qu'un seul sexe.
 */
public class Chalet extends Building{

    /**
     * Le seul sexe accueilli dans ce chalet.
     */
    Character.Sex welcomeSex;

    /**
     * Crée un chalet.
     *
     * @param surface la superficie du chalet
     * @param capacity le nombre maximal de personnages
     * @param sex le seul sexe accueilli
     */
    public Chalet(float surface, int capacity, Character.Sex sex) {
        super(surface, capacity);
        this.welcomeSex = sex;
    }

    /**
     * Accueille un personnage, seulement si c'est un humanoïde du bon sexe.
     *
     * @param c le personnage à accueillir
     * @throws IllegalArgumentException si le personnage n'est pas un humanoïde du bon sexe
     */
    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Humanoids && c.getSex() == this.welcomeSex) super.welcomeCharacter(c);
        else throw new IllegalArgumentException("This character is trying to access a dormitory that is forbidden to them");
    }

    /**
     * Fait se reposer un humanoïde du chalet.
     *
     * @param h l'humanoïde qui se repose
     */
    public void humanoidRest(Humanoids h) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(h)) h.activity(false);
        }
    }




    /**
     * Fait se reposer les humanoïdes présents dans le chalet : ils dorment, récupèrent de la fatigue, puis se réveillent.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            if (c instanceof Humanoids h) {
                humanoidRest(h);
                h.sleep();
                h.rest();
                h.wakeUp();
            }
        }
    }
}
