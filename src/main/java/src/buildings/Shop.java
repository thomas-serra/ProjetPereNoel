package src.buildings;

import src.characters.Character;
import src.characters.humanoids.ChrismasFairy;
import src.characters.humanoids.Pixie;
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
            throw new IllegalArgumentException("Creatures are not allowed to enter the workshop");
    	super.welcomeCharacter(c);
    }

    public void haveFun(Character c) {
    	if (c instanceof VisitingChild || c instanceof Pixie) {
	        List<?> lst = super.getLstCharacters();
	        Iterator<?> it = lst.iterator();
	        for (;it.hasNext();) {
	            if (it.next().equals(c)) c.haveFun();
    	}
    }
}
