package src.characters.humanoids;

import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import src.characters.actions.Work;

public final class Pixie extends Humanoids implements FantasticBeing, HaveFun, Work {
    private boolean prankster = false;

    public Pixie(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    public void toHaveFun() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }

    @Override
    public void toWork() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }

    @Override
    public void doFantasticThings() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }

    public void transformation() {
        this.prankster = !prankster;
    }

    private static enum Prank {
        MAGIC_MILK,SOUP_DOWN,TOILET_PAPER_ROLLS,RESTLESS_EYES,ZIPLINE
    }

    public void makeAPrank(Prank prank) {
        if(prankster) {
            System.out.println("The pixie played the following prank: " + prank);
        }
    }
}