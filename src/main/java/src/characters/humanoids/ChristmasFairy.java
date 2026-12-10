package src.characters.humanoids;

import src.characters.actions.FantasticBeing;
import src.characters.actions.Work;

public final class ChristmasFairy extends Humanoids implements Work, FantasticBeing {
    public ChristmasFairy(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void toWork() {
        setWorking(true);
        increaseMagicLevel();
    }

    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }
}
