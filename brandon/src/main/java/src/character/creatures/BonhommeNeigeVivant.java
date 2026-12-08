package src.personnages.creatures;

import src.personnages.actions.EtreFantastique;

public final class BonhommeNeigeVivant extends Creature implements EtreFantastique {
    private static final int MAX_TURNS_INSIDE = 3;
    private int compteur;
    private boolean estFondu = false;

    public BonhommeNeigeVivant(String nom, Sexe sexe, int age) {
        super(nom, sexe, age);
    }

    @Override
    public void faireDesChosesFantastique() {
        // Todo
        //augmenter sa magie
        augmenterIndicateurMagie();
    }

    public void fondre(){
        this.estFondu = true;
    }

    public void spendTurn(boolean inside) {
        if (inside) {
            compteur++;
        } else {
            compteur = 0;
        }
        if (compteur > MAX_TURNS_INSIDE) {
            fondre();
        }
    }

    public boolean isMelted() {
        return estFondu;
    }
}
