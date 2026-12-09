package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.PostmasterElf;

public class PostOffice extends Building {

    public PostOffice(float surface, int capacity) {
        super(surface, capacity);
    }

    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Werewolf werewolf && werewolf.canAccessHumanoidBuilding(this)) {
            super.welcomeCharacter(c);
            return;
        }
        if (c instanceof Creature) {
            throw new IllegalArgumentException("Creatures are not allowed to enter the post office");
        }
        super.welcomeCharacter(c);
    }

    public void toWork(PostmasterElf postmasterElf) {
        postmasterElf.toWork();
    }
}
