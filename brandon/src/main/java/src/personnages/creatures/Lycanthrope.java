package src.personnages.creatures;
import src.personnages.creatures.lycanthrope.Meute;
import src.personnages.humanoides.Humanoides;

import java.util.Random;

public class Lycanthrope extends Creature {
    private CategoryAge categoryAge;
    private float facteurDomination;
    private char rangDomination;
    private int facteurImpetuosite;
    private Meute meute;
    private double chanceTransfoHumainDef = 0.3d;
    private EtatTransformation etatTransformation = EtatTransformation.LOUP;

    private boolean vivant = true;


    public Lycanthrope(String nom,char sexe , int age) {
        setAge(age);
        setNom(nom);
        setAge(age);
        updateAgeCategory();
    }

    private void updateAgeCategory() {
        int age = getAge();
        if (age <= 18) {
            categoryAge = CategoryAge.JEUNE;
        } else if (age <= 50) {
            categoryAge = CategoryAge.ADULTE;
        }
        else categoryAge = CategoryAge.VIEUX;
    }

    private static enum CategoryAge {
        JEUNE,VIEUX,ADULTE
    }

    private void mourir() {
        vivant = false;
    }
    public void transformationHumain() {
        //Todo
        double probabilite = (new Random()).nextDouble();
        if(probabilite <= chanceTransfoHumainDef) this.mourir();
        if(vivant)
            etatTransformation = EtatTransformation.HUMAIN_TEMPORAIRE;
        else
            etatTransformation = EtatTransformation.HUMAIN_DEFINITIF;
    }

    private static enum EtatTransformation {
        HUMAIN_TEMPORAIRE,LOUP,HUMAIN_DEFINITIF
    }


}
