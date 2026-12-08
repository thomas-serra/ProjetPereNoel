package src.personnages.humanoides;

import src.personnages.actions.Travailler;

public class ElfePostier extends Humanoides implements Travailler {
    public ElfePostier(String nom, Sexe sexe, int age) {
        super(nom, sexe, age);
    }

    @Override
    public void travailler() {
        // Todo
        //augmenter sa magie
        augmenterIndicateurMagie();
    }
}
