package src.characters.humanoids;

import src.characters.actions.HaveFun;

public class VisitingChild extends Humanoids implements HaveFun {
    public VisitingChild(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void toHaveFun() {
        // TODO
        // increase its magic x 2
        increaseMagicLevel();
    }

    @Override
    public void increaseMagicLevel() {
        super.setMagicIndicator(getMagicIndicator()*2);
    }

}

