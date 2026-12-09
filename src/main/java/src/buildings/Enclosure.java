package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

public class Enclosure<TypeOfCreature extends Creature> extends Building{

    private Class<TypeOfCreature> enclosureIntended;

    public Enclosure(float surface, int capacity, boolean isClosed, Class<TypeOfCreature> typeOfCreatureClass) {
        super(surface, capacity);
        this.enclosureIntended = typeOfCreatureClass;
        if (isClosed) {
            close();
        } else {
            open();
        }
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (enclosureIntended.isInstance(c)) super.welcomeCharacter(c);
        else throw new IllegalArgumentException("This character is trying to access an enclosure that is forbidden to them");
    }

    public void creatureRest(TypeOfCreature c) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(c)) c.activity(false);
        }
    }



}
