package src.characters.creatures;

import src.characters.creatures.werewolfs.Pack;
import src.characters.creatures.werewolfs.HierarchyRank;
import java.util.Random;

public class Werewolf extends Creature {
    private CategoryAge categoryAge;
    private static final float DEFAULT_DOMINANCE_FACTOR = 50f;
    private static final float RELEGATION_THRESHOLD = 0;
    private float dominanceFactor = DEFAULT_DOMINANCE_FACTOR;
    private HierarchyRank dominationRank;
    private float impulseFactor;
    private Pack pack;
    private double humanTransformationChance = 0.3d;
    private TransformationState transformationState = TransformationState.WOLF;

    private boolean alive = true;
    private boolean inMatingSeason = false;

    public Werewolf(String name, Sex sex , int age) {
        super(name, sex, age);
        updateAgeCategory();
        affectImpulsiveness();
    }
    private void affectImpulsiveness() {
        setFactorImpetuousness((new Random()).nextFloat(1,100));
    }
    public boolean isAlive() {
        return alive;
    }
    public boolean isInMatingSeason() {
        return inMatingSeason || (pack != null && pack.isMatingSeason());
    }
    public void setInMatingSeason(boolean inMatingSeason) {
        this.inMatingSeason = inMatingSeason;
    }
    public Pack getPack() {
        return pack;
    }

    public void setPack(Pack pack) {
        this.pack = pack;
    }

    private void updateAgeCategory() {
        int age = getAge();
        if (age <= 18) {
            categoryAge = CategoryAge.YOUNG;
        } else if (age <= 50) {
            categoryAge = CategoryAge.ADULT;
        }
        else categoryAge = CategoryAge.OLD;
    }

    private static enum CategoryAge {
        YOUNG,OLD,ADULT
    }

    public HierarchyRank getDominationRank() {
        return dominationRank;
    }

    public float getFactorImpetuousness() {
        return impulseFactor;
    }

    public void wolfTransformation() {
        if (transformationState != TransformationState.WOLF && transformationState!= TransformationState.DEFINITIVE_HUMAN)
            transformationState = TransformationState.WOLF;
        else throw new IllegalArgumentException("A werewolf or a definitive human cannot turn into a werewolf");
    }

    public void humanTransformation(double probability) {
        if(transformationState != TransformationState.TEMPORARY_HUMAN && transformationState!= TransformationState.DEFINITIVE_HUMAN) {
            if (probability <= humanTransformationChance) alive = false;
            if (alive)
                transformationState = TransformationState.TEMPORARY_HUMAN;
            else {
                transformationState = TransformationState.DEFINITIVE_HUMAN;
                setPack(null);
            }
        }
        else throw new IllegalArgumentException("A definitive human or a temporary human cannot turn into a human");
    }

    public void setDominationRank(HierarchyRank dominationRank) {
        this.dominationRank = dominationRank;
    }

    public enum TransformationState {
        TEMPORARY_HUMAN,WOLF,DEFINITIVE_HUMAN
    }

    public float getDominanceFactor() {
        return dominanceFactor;
    }

    public void decreaseDominanceFactor() {
        --dominanceFactor;
        if (isBelowRelegationThreshold()) relegation();
    }
    private void increaseDominanceFactor() {
        ++dominanceFactor;
    }

    public void tradeBestRank(Werewolf w) {
        if(!HierarchyRank.compareHierarchy(this.dominationRank,w.getDominationRank())) {
            HierarchyRank tmp = this.dominationRank;
            this.dominationRank = w.getDominationRank();
            w.setDominationRank(tmp);
        }
    }
    public void setFactorImpetuousness(float impulseFactor) {
        this.impulseFactor = impulseFactor;
    }

    public void setDominanceFactor(float dominanceFactor) {
        this.dominanceFactor = dominanceFactor;
    }

    public double getHumanTransformationChance() {
        return humanTransformationChance;
    }

    public TransformationState getTransformationState() {
        return transformationState;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Werewolf{");
        stringBuilder.append("name=" + getName());
        stringBuilder.append(", age=" + getAge());
        stringBuilder.append(", sex=" + getSex());
        stringBuilder.append(", categoryAge=" + categoryAge);
        stringBuilder.append( ", dominanceFactor=" + dominanceFactor);
        stringBuilder.append( ", impulseFactor=" + impulseFactor);
        stringBuilder.append(", dominationRank=" + (dominationRank == null ? "none" : dominationRank.getValue()));
        stringBuilder.append(", pack=") ;
        stringBuilder.append(pack == null ? "loneWolf" : pack.getPackName());
        stringBuilder.append(", humanTransformationChance=" + humanTransformationChance);
        stringBuilder.append(", transformationState=" + transformationState);
        stringBuilder.append(", alive=" + alive + '}');
        return stringBuilder.toString();
    }

    public boolean isBelowRelegationThreshold() {
        return dominanceFactor <= RELEGATION_THRESHOLD;
    }
    public boolean relegation() {
        if(pack == null || this.getDominationRank() == null) return false;

        if(pack.isLastWerewolfRankANDsex(this) || this.getDominationRank() == HierarchyRank.OMEGA)
            return false;
        else if(HierarchyRank.values()[this.getDominationRank().ordinal()+1] == HierarchyRank.OMEGA) {
            pack.passOmega(this);
            setDominanceFactor(DEFAULT_DOMINANCE_FACTOR);
        }
        else {
            setDominationRank(HierarchyRank.values()[this.getDominationRank().ordinal()+1]);
            setDominanceFactor(DEFAULT_DOMINANCE_FACTOR);
        }
        return true;
    }
    private boolean canDominate(Werewolf werewolf) {
        boolean canDominate = false;
        if (pack != null && this.impulseFactor >= werewolf.getFactorImpetuousness()
                && pack.getAlphaCouple().getFemaleAlpha() != werewolf
                    && !((this.getSex() == Sex.FEMALE) && werewolf == pack.getAlphaCouple().getMaleAlpha())) {
            canDominate = true;
        }

        return canDominate;
    }
    public void attemptDomination(Werewolf werewolf) {
        if (pack == null) return;
        if (!canDominate(werewolf))
            throw new IllegalArgumentException("Domination attempt failed");

        if (this.impulseFactor >= werewolf.getFactorImpetuousness()) {
            werewolf.decreaseDominanceFactor();
            this.increaseDominanceFactor();
            tradeBestRank(werewolf);
            if (this.getSex() == Sex.MALE && werewolf == pack.getAlphaCouple().getMaleAlpha()) {
                pack.newAlphaCouple(this,werewolf);
            }
            pack.updateRelegations();
        }

        else this.decreaseDominanceFactor();
        // TODO: become aggressive after a failed attempt
    }
}
