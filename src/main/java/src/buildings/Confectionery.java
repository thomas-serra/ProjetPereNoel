package src.buildings;

import src.modules.Food;
import src.characters.Character;
import java.util.Iterator;
import java.util.List;

public class Confectionery extends Building{
    public Confectionery(float surface, int capacity) {
        super(surface, capacity);
    }

    // TODO: add observers for resting

    public void restore(Character c, Food food) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(c)) c.eat(food);
        }
    }
}
