package src.characters.creatures;

import src.characters.actions.FantasticBeing;

public final class LivingSnowman extends Creature implements FantasticBeing {
    private static final int MAX_TURNS_INSIDE = 3;
    private int counter;
    private boolean isMelted = false;

    public LivingSnowman(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void doFantasticThings() {
        // TODO
        // increase its magic
        increaseMagicLevel();
    }

    public void toMelt(){
        this.isMelted = true;
    }

    public void spendTurn(boolean inside) {
        if (inside) {
            counter++;
        } else {
            counter = 0;
        }
        if (counter > MAX_TURNS_INSIDE) {
            toMelt();
        }
    }

    public boolean isMelted() {
        return isMelted;
    }

    @Override
    public boolean canDevour() {
        return super.canDevour() && !isMelted;
    }
}
