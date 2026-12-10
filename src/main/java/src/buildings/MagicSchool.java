package src.buildings;

import src.characters.Character;
import src.characters.actions.FantasticBeing;
import java.util.Iterator;
import java.util.List;

public class MagicSchool extends Building{
    public MagicSchool(float surface, int capacity) {
        super(surface, capacity);
    }

    public void doFantasticThings(Character c) {
        if (c instanceof FantasticBeing being) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) being.doFantasticThings();
            }
        }
    }
}
