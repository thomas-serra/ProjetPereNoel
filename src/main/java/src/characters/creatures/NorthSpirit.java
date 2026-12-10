package src.characters.creatures;

import src.characters.actions.FantasticBeing;

/**
 * Esprit du Nord : créature qui est un être fantastique.
 */
public final class NorthSpirit extends Creature implements FantasticBeing {

    /**
     * Crée un esprit du Nord.
     *
     * @param name le nom de l'esprit
     * @param sex le sexe de l'esprit
     * @param age l'âge de l'esprit
     */
    public NorthSpirit(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Se comporte en être fantastique : sa magie augmente.
     */
    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }
}
