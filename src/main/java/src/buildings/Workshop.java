package src.buildings;

import src.characters.Character;
import src.characters.actions.Work;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Pixie;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

public class Workshop extends Building {

    public Workshop(float surface, int capacity) {
        super(surface, capacity);
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Creature)
            throw new IllegalArgumentException("Creatures are not allowed to enter the workshop");
        super.welcomeCharacter(c);
    }

    public void toWork(Character c) {
        if (c instanceof Pixie || c instanceof ChristmasFairy) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) ((Work) c).toWork();
            }
        }
        else
            throw new IllegalArgumentException("Only pixies and Christmas fairies can work in the workshop");
    }
}
