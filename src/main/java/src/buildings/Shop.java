package src.buildings;

import src.characters.Character;
import src.characters.actions.HaveFun;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

public class Shop extends Building {

    public Shop(float surface, int capacity) {
        super(surface, capacity);
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Creature)
            throw new IllegalArgumentException("Creatures are not allowed to enter the shop");
        super.welcomeCharacter(c);
    }

    public void haveFun(Character c) {
        if (c instanceof HaveFun funLover) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) funLover.toHaveFun();
            }
        }
    }
}
