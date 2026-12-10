package src.characters.humanoids;

import src.characters.actions.HaveFun;

/**
 * Enfant visiteur : humanoïde qui se divertit partout où il va. Sa magie de Noël compte double.
 */
public final class VisitingChild extends Humanoids implements HaveFun {

    /**
     * Crée un enfant visiteur.
     *
     * @param name le nom de l'enfant
     * @param sex le sexe de l'enfant
     * @param age l'âge de l'enfant
     */
    public VisitingChild(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Se divertit : la magie de l'enfant augmente.
     */
    @Override
    public void toHaveFun() {
        increaseMagicLevel();
    }

    /**
     * Augmente la magie de 2 au lieu de 1, parce que la magie d'un enfant visiteur compte double.
     */
    @Override
    public void increaseMagicLevel() {
        super.setMagicIndicator(getMagicIndicator() + 2);
    }
}
