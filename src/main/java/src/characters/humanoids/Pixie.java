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
        // Todo
        //augmenter sa magie
        increaseMagicLevel();
    }

    @Override
    public void toWork() {
        // Todo
        //augmenter sa magie
        increaseMagicLevel();
    }

    @Override
    public void doFantasticThings() {
        // Todo
        //augmenter sa magie
        increaseMagicLevel();
    }

    public void transformation() {
        this.prankster = !prankster;
    }

    private static enum Farce {
        MAGIC_MILK,SOUP_DOWN,TOILET_PAPER_ROLLS,RESTLESS_EYES,ZIPLINE
    }

    public void makeAFarce(Farce farce) {
        if(prankster) {
            System.out.println("Le lutin a effectué la farce suivante : " + farce);
        }
    }
}