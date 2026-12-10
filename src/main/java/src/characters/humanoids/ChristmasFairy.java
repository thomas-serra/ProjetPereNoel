package src.characters.humanoids;

import src.characters.actions.FantasticBeing;
import src.characters.actions.Work;

/**
 * Fée de Noël : humanoïde qui travaille dans les ateliers et qui est un être fantastique.
 */
public final class ChristmasFairy extends Humanoids implements Work, FantasticBeing {

    /**
     * Crée une fée de Noël.
     *
     * @param name le nom de la fée
     * @param sex le sexe de la fée
     * @param age l'âge de la fée
     */
    public ChristmasFairy(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Travaille : la fée est au travail et sa magie augmente.
     */
    @Override
    public void toWork() {
        setWorking(true);
        increaseMagicLevel();
    }

    /**
     * Se comporte en être fantastique : sa magie augmente.
     */
    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }
}
