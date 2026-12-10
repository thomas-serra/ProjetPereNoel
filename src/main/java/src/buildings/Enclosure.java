package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

/**
 * Enclos : n'accueille qu'une seule sorte de créature et lui permet de se reposer. Certains enclos sont ouverts.
 *
 * @param <TypeOfCreature> la seule sorte de créature accueillie
 */
public class Enclosure<TypeOfCreature extends Creature> extends Building{

    /**
     * La seule sorte de créature accueillie.
     */
    private Class<TypeOfCreature> enclosureIntended;

    /**
     * Crée un enclos.
     *
     * @param surface la superficie de l'enclos
     * @param capacity le nombre maximal de créatures
     * @param isClosed vrai pour un enclos fermé, faux pour un enclos ouvert
     * @param typeOfCreatureClass la seule sorte de créature accueillie
     */
    public Enclosure(float surface, int capacity, boolean isClosed, Class<TypeOfCreature> typeOfCreatureClass) {
        super(surface, capacity);
        this.enclosureIntended = typeOfCreatureClass;
        if (isClosed) {
            close();
        } else {
            open();
        }
    }

    /**
     * Accueille un personnage, seulement s'il est de la sorte de créature de l'enclos.
     *
     * @param c le personnage à accueillir
     * @throws IllegalArgumentException si le personnage n'est pas de la bonne sorte
     */
    @Override
    public void welcomeCharacter(Character c) {
        if (enclosureIntended.isInstance(c)) super.welcomeCharacter(c);
        else throw new IllegalArgumentException("This character is trying to access an enclosure that is forbidden to them");
    }

    /**
     * Fait se reposer une créature de l'enclos.
     *
     * @param c la créature qui se repose
     */
    public void creatureRest(TypeOfCreature c) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(c)) c.activity(false);
        }
    }




    /**
     * Fait se reposer les créatures présentes dans l'enclos : elles dorment, récupèrent de la fatigue, puis se réveillent.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            if (enclosureIntended.isInstance(c)) {
                creatureRest(enclosureIntended.cast(c));
                c.sleep();
                c.rest();
                c.wakeUp();
            }
        }
    }
}
