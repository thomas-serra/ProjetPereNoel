package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.humanoids.PostmasterElf;

public class PostOffice extends Building{

    public PostOffice(float surface, int capacity) {
        super(surface, capacity);
    }


    @Override
    public void welcomeCharacter(Character c) {

        if (c instanceof Creature)
            throw new IllegalArgumentException("Les creatures sont interdits d'acceder au bureau de poste");
        super.welcomeCharacter(c);
    }

    public void toWork(PostmasterElf postmasterElf) {
        postmasterElf.toWork();
    }
}
