package src.personnages.humanoides;
import src.personnages.actions.Travailler;

public final class FeeNoel extends Humanoides implements Travailler {
    public FeeNoel(String nom, Sexe sexe, int age) {
        super(nom, sexe, age);
    }

    @Override
    public void travailler() {
        // Todo
        //augmenter sa magie
        augmenterIndicateurMagie();
    }
}
