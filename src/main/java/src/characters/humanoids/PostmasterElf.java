package src.characters.humanoids;

import src.characters.actions.Work;

/**
 * Elfe postier : humanoïde qui travaille au bureau de poste.
 */
public final class PostmasterElf extends Humanoids implements Work {

    /**
     * Crée un elfe postier.
     *
     * @param name le nom de l'elfe
     * @param sex le sexe de l'elfe
     * @param age l'âge de l'elfe
     */
    public PostmasterElf(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Travaille : l'elfe est au travail et sa magie augmente.
     */
    @Override
    public void toWork() {
        setWorking(true);
        increaseMagicLevel();
    }
}
