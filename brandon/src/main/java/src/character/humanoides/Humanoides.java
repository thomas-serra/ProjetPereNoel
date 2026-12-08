package src.personnages.humanoides;

import src.personnages.Personnage;

public class Humanoides extends Personnage {
    public Humanoides(String nom, Sexe sexe, int age) {
        super(nom, sexe, age);
    }

    private boolean vivant  = true;
}
