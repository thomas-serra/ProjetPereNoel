package src.buildings;

import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

public class Enclosure<TypeOfCreature extends Creature> extends Building{

    private Class<TypeOfCreature> enclosureIntended;

    public Enclosure(float surface, int capacity, boolean isClosed, Class<TypeOfCreature> typeOfCreatureClass) {
        super(surface, capacity);
        this.enclosureIntended = typeOfCreatureClass;
        if (!isClosed) {
            open();
        }
    }

    public void welcomeCharacter(TypeOfCreature c) {
        if (enclosureIntended.isInstance(c)) super.welcomeCharacter(c);
        else throw new IllegalArgumentException("Ce Personnage essaie d'acceder  à un enclos qui lui est interdit");
    }

    public void humanoidRest(TypeOfCreature c) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(c)) c.activite(false);
        }
    }



}
