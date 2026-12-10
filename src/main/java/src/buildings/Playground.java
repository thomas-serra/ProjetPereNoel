package src.buildings;

import src.characters.Character;
import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import java.util.Iterator;
import java.util.List;

public class Playground extends Building {

    public Playground(float surface, int capacity) {
        super(surface, capacity);
        open();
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

    @Override
    protected int getDegradationRate() {
        return 5;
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
