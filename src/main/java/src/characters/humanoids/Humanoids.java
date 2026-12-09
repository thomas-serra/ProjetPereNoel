package src.characters.humanoids;

import src.characters.Character;

public class Humanoids extends Character {
    public Humanoids(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    private boolean alive = true;
}
