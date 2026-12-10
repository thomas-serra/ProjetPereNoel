package src.characters.creatures;

import src.characters.actions.FantasticBeing;

public class NorthSpirit extends Creature implements FantasticBeing {
    public NorthSpirit(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }
}
