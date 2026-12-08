package src.personnages.creatures;
import src.personnages.creatures.lycanthrope.Meute;
import src.personnages.creatures.lycanthrope.RangHierarchie;

import java.util.Random;

public class Lycanthrope extends Creature {
    private CategoryAge categoryAge;
    private static final float FACTEUR_DOMINATION_DEFAUT = 50f;
    private static final float SEUIL_RELEGATION = 0;
    private float facteurDomination = FACTEUR_DOMINATION_DEFAUT;
    private RangHierarchie rangDomination;
    private float facteurImpetuosite;
    private Meute meute;
    private double chanceTransfoHumainDef = 0.3d;
    private EtatTransformation etatTransformation = EtatTransformation.LOUP;

    private boolean vivant = true;

    public Lycanthrope(String nom, Sexe sexe , int age) {
        setAge(age);
        setNom(nom);
        setSexe(sexe);
        updateAgeCategory();
        affecterImpetuosite();
    }
    private void affecterImpetuosite() {
        setFacteurImpetuosite((new Random()).nextFloat(1,100));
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

    public float getFacteurImpetuosite() {
        return facteurImpetuosite;
    }

    public void transformationLoup() {
        if (etatTransformation != EtatTransformation.LOUP && etatTransformation!= EtatTransformation.HUMAIN_DEFINITIF)
            etatTransformation = EtatTransformation.LOUP;
        else throw new IllegalArgumentException("Un lycanthrope ou un humain definitif peuvent pas se transformer en lycanthrope");
    }

    public void transformationHumain(double probabilite) {
        if(etatTransformation != EtatTransformation.HUMAIN_TEMPORAIRE && etatTransformation!= EtatTransformation.HUMAIN_DEFINITIF) {
            if (probabilite <= chanceTransfoHumainDef) vivant = false;
            if (vivant)
                etatTransformation = EtatTransformation.HUMAIN_TEMPORAIRE;
            else {
                etatTransformation = EtatTransformation.HUMAIN_DEFINITIF;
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

    public float getFacteurDomination() {
        return facteurDomination;
    }

    public void baisserFacteurDomination() {
        --facteurDomination;
        if (estSousSeuilReleguation()) relegation();
    }
    private void augmenterFacteurDomination() {
        ++facteurDomination;
    }

    public void echangeMeilleurRang(Lycanthrope l) {
        if(!RangHierarchie.comparerHierarchie(this.rangDomination,l.getRangDomination())) {
            RangHierarchie tmp = this.rangDomination;
            this.rangDomination = l.getRangDomination();
            l.setRangDomination(tmp);
        }
    }
    public void setFacteurImpetuosite(float facteurImpetuosite) {
        this.facteurImpetuosite = facteurImpetuosite;
    }

    public void setFacteurDomination(float facteurDomination) {
        this.facteurDomination = facteurDomination;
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

    public boolean estSousSeuilReleguation() {
        return facteurDomination <= SEUIL_RELEGATION;
    }
    public boolean relegation() {
        if(meute == null || this.getRangDomination() == null) return false;

        if(meute.estDernierLycanthropeRangETSexe(this) || this.getRangDomination() == RangHierarchie.OMEGA)
            return false;
        else if(RangHierarchie.values()[this.getRangDomination().ordinal()+1] == RangHierarchie.OMEGA) {
            meute.passerOmega(this);
            setFacteurDomination(FACTEUR_DOMINATION_DEFAUT);
        }
        else {
            setRangDomination(RangHierarchie.values()[this.getRangDomination().ordinal()+1]);
            setFacteurDomination(FACTEUR_DOMINATION_DEFAUT);
        }
        return true;
    }
    private boolean peutDominer(Lycanthrope lycanthrope) {
        boolean peutDominer = false;
        if (meute != null && this.facteurImpetuosite >= lycanthrope.getFacteurImpetuosite()
                && meute.getCoupleAlpha().getFemelleAlpha() != lycanthrope
                    && !((this.getSexe() == FEMALE) && lycanthrope == meute.getCoupleAlpha().getMaleAlpha())) {
            peutDominer = true;
        }

        return peutDominer;
    }
    public void tentativeDomination(Lycanthrope lycanthrope) {
        if (meute == null) return;
        if (!peutDominer(lycanthrope))
            throw new IllegalArgumentException("Echec de tentative de domination");

        if (this.facteurImpetuosite >= lycanthrope.getFacteurImpetuosite()) {
            lycanthrope.baisserFacteurDomination();
            this.augmenterFacteurDomination();
            echangeMeilleurRang(lycanthrope);
            if (this.getSexe() == MALE && lycanthrope == meute.getCoupleAlpha().getMaleAlpha()) {
                meute.nouveauCoupleAlpha(this,lycanthrope);
            }
            meute.updateRelegations();
        }

        else this.baisserFacteurDomination();
        // Todo manque lors d'un echec se rendre agressif
    }
}
