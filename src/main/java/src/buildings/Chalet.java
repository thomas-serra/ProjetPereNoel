package src.buildings;

import src.characters.humanoids.Humanoids;
import java.util.Iterator;
import java.util.List;

public class Chalet extends Building{

    Character.Sex welcomeSex;

    public Chalet(float surface, int capacity, Character.Sex sex) {
        super(surface, capacity);
        this.welcomeSex = sex;
    }

    public void welcomeCharacter(Humanoids h) {
        if (h instanceof Humanoids && h.getSexe() == this.welcomeSex) super.accueillirPersonnage(h);
        else throw new IllegalArgumentException("Ce Personnage essaie d'acceder a un dortoir qui lui est interdit");
    }

    public void humanoidRest(Humanoids h) {
        List<?> lst = super.getLstPersonnages();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(h)) h.activite(false);
        }
    }



}
