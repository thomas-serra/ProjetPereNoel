package src.personnages.creatures;
import src.personnages.creatures.lycanthrope.Meute;
import src.personnages.creatures.lycanthrope.RangHierarchie;

public class Lycanthrope extends Creature {
    private CategoryAge categoryAge;
    private float facteurDomination;
    private RangHierarchie rangDomination;
    private int facteurImpetuosite;
    private Meute meute;
    private double chanceTransfoHumainDef = 0.3d;
    private EtatTransformation etatTransformation = EtatTransformation.LOUP;

    private boolean vivant = true;


    public Lycanthrope(String nom,char sexe , int age) {
        setAge(age);
        setNom(nom);
        setSexe(sexe);
        updateAgeCategory();
    }
    public boolean estVivant() {
        return vivant;
    }
    public Meute getMeute() {
        return meute;
    }

    public void setMeute(Meute meute) {
        this.meute = meute;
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

    public RangHierarchie getRangDomination() {
        return rangDomination;
    }

    public int getFacteurImpetuosite() {
        return facteurImpetuosite;
    }

    public void transformationLoup() {
        if (etatTransformation != EtatTransformation.LOUP && etatTransformation!= EtatTransformation.HUMAIN_DEFINITIF)
            etatTransformation = EtatTransformation.LOUP;
        else throw new IllegalArgumentException("Un lycanthrope ou un humain definitif peuvent pas se transformer en lycanthrope");
    }

    public void transformationHumain(double probabilite) {
        if(etatTransformation != EtatTransformation.HUMAIN_TEMPORAIRE && etatTransformation!= EtatTransformation.HUMAIN_DEFINITIF) {
            if (probabilite <= chanceTransfoHumainDef) this.mourir();
            if (vivant)
                etatTransformation = EtatTransformation.HUMAIN_TEMPORAIRE;
            else {
                etatTransformation = EtatTransformation.HUMAIN_DEFINITIF;
                vivant = false;
                setMeute(null);
            }
        }
        else throw new IllegalArgumentException("humain definitif ou un humain temporaire peuvent pas se transformer en lycanthrope");
    }

    public void setRangDomination(RangHierarchie rangDomination) {
        this.rangDomination = rangDomination;
    }

    public enum EtatTransformation {
        HUMAIN_TEMPORAIRE,LOUP,HUMAIN_DEFINITIF
    }



    public double getChanceTransfoHumainDef() {
        return chanceTransfoHumainDef;
    }

    public EtatTransformation getEtatTransformation() {
        return etatTransformation;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Lycanthrope{");
        stringBuilder.append("nom=" + getNom());
        stringBuilder.append(", age=" + getAge());
        stringBuilder.append(", sexe=" + getSexe());
        stringBuilder.append(", categoryAge=" + categoryAge);
        stringBuilder.append( ", facteurDomination=" + facteurDomination);
        stringBuilder.append( ", facteurImpetuosite=" + facteurImpetuosite);
        stringBuilder.append(", rangDomination=" + (rangDomination == null ? "aucun" : rangDomination.getValue()));
        stringBuilder.append(", meute=") ;
        stringBuilder.append(meute == null ? "LoupSolitaire" : meute.getNomMeute());
        stringBuilder.append(", chanceTransfoHumainDef=" + chanceTransfoHumainDef);
        stringBuilder.append(", etatTransformation=" + etatTransformation);
        stringBuilder.append(", vivant=" + vivant + '}');
        return stringBuilder.toString();
    }
}
