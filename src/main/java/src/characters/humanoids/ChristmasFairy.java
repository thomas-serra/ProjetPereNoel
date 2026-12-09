package src.characters.humanoids;

import src.characters.actions.Work;

public final class ChristmasFairy extends Humanoids implements Work {
    public ChristmasFairy(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void toWork() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }
}
