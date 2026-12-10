package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.humanoids.PostmasterElf;
import java.util.Iterator;
import java.util.List;

public class PostOffice extends Building{

    public PostOffice(float surface, int capacity) {
        super(surface, capacity);
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Creature)
            throw new IllegalArgumentException("Creatures are not allowed to enter the post office");
        super.welcomeCharacter(c);
    }

    public void toWork(PostmasterElf postmasterElf) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(postmasterElf)) postmasterElf.toWork();
        }
    }
}
