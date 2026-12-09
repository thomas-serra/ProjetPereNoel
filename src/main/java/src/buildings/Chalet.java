package src.buildings;

import src.characters.Character;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.Humanoids;

import java.util.Iterator;
import java.util.List;

public class Chalet extends Building {

    Character.Sex welcomeSex;

    public Chalet(float surface, int capacity, Character.Sex sex) {
        super(surface, capacity);
        this.welcomeSex = sex;
    }

    public Character.Sex getWelcomeSex() {
        return welcomeSex;
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Humanoids && c.getSex() == this.welcomeSex) {
            super.welcomeCharacter(c);
        } else if (c instanceof Werewolf werewolf && werewolf.canAccessHumanoidBuilding(this)) {
            super.welcomeCharacter(c);
        } else {
            throw new IllegalArgumentException("This character is trying to access a dormitory that is forbidden to them");
        }
    }

    public void humanoidRest(Humanoids h) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (; it.hasNext(); ) {
            if (it.next().equals(h)) {
                h.activity(false);
            }
        }
    }
}
