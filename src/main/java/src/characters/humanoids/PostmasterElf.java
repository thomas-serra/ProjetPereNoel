package src.characters.humanoids;

import src.characters.actions.Work;

public class PostmasterElf extends Humanoids implements Work {
    public PostmasterElf(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void toWork() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }
}
