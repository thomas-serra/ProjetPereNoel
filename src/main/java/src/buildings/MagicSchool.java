package src.buildings;

import src.characters.Character;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.ChrismasFairy;
import src.characters.creatures.Werewolf;
import src.characters.creatures.LivingSnowman;
import src.characters.creatures.NorthSpirit;
import java.util.Iterator;
import java.util.List;

public class MagicSchool extends Building{
    public MagicSchool(float surface, int capacity) {
        super(surface, capacity);
    }

    public void doFantasticThings(Character c) {
        if (c instanceof Pixie || c instanceof ChrismasFairy || c instanceof Werewolf || c instanceof LivingSnowman || c instanceof NorthSpirit) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) c.doFantasticThings();
        }
    }
}
