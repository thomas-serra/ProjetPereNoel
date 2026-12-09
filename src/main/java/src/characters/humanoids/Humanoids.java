package src.characters.humanoids;

import src.characters.Character;

public class Humanoids extends Character {
    public Humanoids(String name, Sexe sex, int age) {
        super(name, sex, age);
    }

    private boolean alive = true;
}
