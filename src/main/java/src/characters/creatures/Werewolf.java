package src.characters.creatures;

import src.characters.actions.FantasticBeing;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.events.Howl;
import src.events.HowlChannel;
import src.village.Place;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Loup-garou : créature qui est un être fantastique et vit en meute, ou seule en tant que loup-garou solitaire.
 * Dans sa meute, il a un rang, un facteur de domination et une impétuosité ; il peut essayer de dominer d'autres membres.
 * Sous forme de loup, il hurle, et ses hurlements sont entendus par tous les loups-garous du monde.
 * Il peut se transformer en humain, pour un temps ou pour toujours.
 */
public final class Werewolf extends Creature implements FantasticBeing {

    /**
     * Catégorie d'âge du loup-garou : jeune, adulte ou vieux.
     */
    private CategoryAge categoryAge;

    /**
     * Facteur de domination au départ, et après une rétrogradation.
     */
    private static final float DEFAULT_DOMINANCE_FACTOR = 50f;

    /**
     * À ce facteur de domination ou en dessous, le loup-garou perd un rang.
     */
    private static final float RELEGATION_THRESHOLD = 0;

    /**
     * Facteur de domination : il monte quand le loup-garou domine, il baisse quand il est dominé ou échoue.
     */
    private float dominanceFactor = DEFAULT_DOMINANCE_FACTOR;

    /**
     * Rang dans la meute, ou null pour un loup-garou solitaire.
     */
    private HierarchyRank dominationRank;

    /**
     * Impétuosité : un loup-garou ne peut dominer qu'un loup-garou moins impétueux.
     */
    private float impulseFactor;

    /**
     * Meute du loup-garou, ou null s'il est solitaire.
     */
    private Pack pack;

    /**
     * Chance, de 0 à 1, qu'une transformation en humain soit définitive.
     */
    private double humanTransformationChance = 0.3d;

    /**
     * Chance, de 0 à 1, de quitter la meute après avoir échoué à devenir le mâle alpha.
     */
    private double solitaryDispersionChance = 0.3d;

    /**
     * Chance, de 0 à 1, de répondre au hurlement d'appartenance d'une autre meute.
     */
    private double otherPackHowlResponseChance = 0.5d;

    /**
     * Forme actuelle : loup, humain temporaire ou humain définitif.
     */
    private TransformationState transformationState = TransformationState.WOLF;

    /**
     * Vrai tant que le loup-garou est vivant.
     */
    private boolean alive = true;

    /**
     * Vrai pendant la saison des amours.
     */
    private boolean inMatingSeason = false;

    /**
     * Vrai si le loup-garou a essayé de devenir le mâle alpha de sa meute.
     */
    private boolean attemptedToBecomeMaleAlpha = false;

    /**
     * Vrai si le loup-garou a quitté sa meute pour devenir solitaire.
     */
    private boolean dispersedSolitary = false;

    /**
     * Lieu où se trouve le loup-garou solitaire, ou null.
     */
    private Place currentPlace;

    /**
     * Hurlements émis par le loup-garou.
     */
    private final List<Howl> emittedHowls = new ArrayList<>();

    /**
     * Loups-garous qui lui ont envoyé un hurlement de domination et attendent une réponse.
     */
    private final Set<Werewolf> pendingDominationChallengers = new HashSet<>();

    /**
     * Probabilité imposée pour les réponses des autres meutes, utilisée pour que les tests donnent toujours le même résultat, ou null.
     */
    private static Double forcedOtherPackResponseProbability = null;

    /**
     * Crée un loup-garou sous forme de loup, avec une impétuosité au hasard.
     *
     * @param name le nom du loup-garou
     * @param sex le sexe du loup-garou
     * @param age l'âge du loup-garou, qui donne sa catégorie d'âge
     */
    public Werewolf(String name, Sex sex, int age) {
        super(name, sex, age);
        updateAgeCategory();
        affectImpulsiveness();
    }

    /**
     * Donne au loup-garou une impétuosité au hasard entre 1 et 100.
     */
    private void affectImpulsiveness() {
        setFactorImpetuousness((new Random()).nextFloat(1, 100));
    }

    /**
     * Indique si le loup-garou est vivant.
     *
     * @return vrai s'il est vivant
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Indique si le loup-garou peut hurler : il doit être vivant et sous forme de loup.
     *
     * @return vrai s'il peut hurler
     */
    public boolean canHowl() {
        return alive && transformationState == TransformationState.WOLF;
    }

    /**
     * Indique si le loup-garou est solitaire, c'est-à-dire sans meute.
     *
     * @return vrai s'il est solitaire
     */
    public boolean isSolitary() {
        return pack == null;
    }

    /**
     * Indique si le loup-garou a essayé de devenir le mâle alpha.
     *
     * @return vrai s'il a essayé
     */
    public boolean hasAttemptedToBecomeMaleAlpha() {
        return attemptedToBecomeMaleAlpha;
    }

    /**
     * Donne la chance de quitter la meute après avoir échoué à devenir le mâle alpha.
     *
     * @return la chance, de 0 à 1
     */
    public double getSolitaryDispersionChance() {
        return solitaryDispersionChance;
    }

    /**
     * Change la chance de quitter la meute après avoir échoué à devenir le mâle alpha.
     *
     * @param solitaryDispersionChance la nouvelle chance, de 0 à 1
     * @throws IllegalArgumentException si la chance n'est pas entre 0 et 1
     */
    public void setSolitaryDispersionChance(double solitaryDispersionChance) {
        if (solitaryDispersionChance < 0.0d || solitaryDispersionChance > 1.0d) {
            throw new IllegalArgumentException("Dispersion chance must be between 0.0 and 1.0");
        }
        this.solitaryDispersionChance = solitaryDispersionChance;
    }

    /**
     * Donne la chance de répondre au hurlement d'appartenance d'une autre meute.
     *
     * @return la chance, de 0 à 1
     */
    public double getOtherPackHowlResponseChance() {
        return otherPackHowlResponseChance;
    }

    /**
     * Change la chance de répondre au hurlement d'appartenance d'une autre meute.
     *
     * @param otherPackHowlResponseChance la nouvelle chance, de 0 à 1
     * @throws IllegalArgumentException si la chance n'est pas entre 0 et 1
     */
    public void setOtherPackHowlResponseChance(double otherPackHowlResponseChance) {
        if (otherPackHowlResponseChance < 0.0d || otherPackHowlResponseChance > 1.0d) {
            throw new IllegalArgumentException("Other pack howl response chance must be between 0.0 and 1.0");
        }
        this.otherPackHowlResponseChance = otherPackHowlResponseChance;
    }

    /**
     * Donne les hurlements émis par le loup-garou. La liste ne peut pas être modifiée.
     *
     * @return les hurlements émis
     */
    public List<Howl> getEmittedHowls() {
        return Collections.unmodifiableList(emittedHowls);
    }

    /**
     * Hurle sans viser personne.
     *
     * @param type la sorte de hurlement
     * @return le hurlement émis
     * @throws IllegalArgumentException si la sorte est null ou si le hurlement a besoin d'une cible
     * @throws IllegalStateException si le loup-garou ne peut pas hurler
     */
    public Howl howl(Howl.Type type) {
        return howl(type, null);
    }

    /**
     * Hurle, en suivant les règles de chaque sorte de hurlement.
     *
     * @param type la sorte de hurlement
     * @param target le loup-garou visé par le hurlement, ou null
     * @return le hurlement émis
     * @throws IllegalArgumentException si la sorte est null ou si la cible n'est pas permise
     * @throws IllegalStateException si le loup-garou ne peut pas hurler, ou si un solitaire hurle son appartenance à une meute
     */
    public Howl howl(Howl.Type type, Werewolf target) {
        if (type == null) {
            throw new IllegalArgumentException("Howl type cannot be null");
        }
        if (!canHowl()) {
            throw new IllegalStateException("Only an alive werewolf in wolf form can howl");
        }
        return switch (type) {
            case PACK_AFFILIATION -> {
                if (isSolitary()) {
                    throw new IllegalStateException("A solitary werewolf cannot howl pack affiliation");
                }
                yield emitHowl(Howl.Type.PACK_AFFILIATION, target, false);
            }
            case DOMINATION -> {
                if (target == null || target == this) {
                    throw new IllegalArgumentException("Domination howl must target another werewolf");
                }
                target.recordDominationChallengeFrom(this);
                yield emitHowl(Howl.Type.DOMINATION, target, false);
            }
            case SUBMISSION -> howlSubmission(target);
            case AGGRESSION -> howlAggression(target);
        };
    }

    /**
     * Hurle son appartenance à sa meute. Sa meute répond, et peut-être des membres d'autres meutes.
     *
     * @return le hurlement émis
     * @throws IllegalStateException si le loup-garou ne peut pas hurler ou est solitaire
     */
    public Howl howlPackAffiliation() {
        return howl(Howl.Type.PACK_AFFILIATION);
    }

    /**
     * Version déterministe de {@link #howlPackAffiliation()} qui permet de décider si les membres des autres meutes répondent.
     *
     * @param otherPackResponseProbability valeur de probabilité dans [0.0, 1.0] comparée à la chance de réponse
     * @return le premier hurlement d'appartenance à la meute émis par ce loup-garou
     * @throws IllegalArgumentException si la probabilité n'est pas entre 0 et 1
     */
    public Howl howlPackAffiliation(double otherPackResponseProbability) {
        if (otherPackResponseProbability < 0.0d || otherPackResponseProbability > 1.0d) {
            throw new IllegalArgumentException("Probability must be between 0.0 and 1.0");
        }
        Double previous = forcedOtherPackResponseProbability;
        forcedOtherPackResponseProbability = otherPackResponseProbability;
        try {
            return howlPackAffiliation();
        } finally {
            forcedOtherPackResponseProbability = previous;
        }
    }

    /**
     * Crée un hurlement, le garde et l'envoie sur le canal des hurlements.
     *
     * @param type la sorte de hurlement
     * @param target le loup-garou visé par le hurlement, ou null
     * @param response vrai si le hurlement répond à un autre hurlement
     * @return le hurlement émis
     * @throws IllegalStateException si le loup-garou ne peut pas hurler
     */
    private Howl emitHowl(Howl.Type type, Werewolf target, boolean response) {
        if (!canHowl()) {
            throw new IllegalStateException("Only an alive werewolf in wolf form can howl");
        }
        Howl howl = new Howl(type, this, target, response);
        emittedHowls.add(howl);
        HowlChannel.getInstance().broadcast(howl);
        return howl;
    }

    /**
     * Entend un hurlement, avec une chance au hasard de répondre à une autre meute.
     *
     * @param howl le hurlement entendu
     */
    @Override
    public void onHowlHeard(Howl howl) {
        double roll = (forcedOtherPackResponseProbability != null)
                ? forcedOtherPackResponseProbability
                : new Random().nextDouble();
        onHowlHeard(howl, roll);
    }

    /**
     * Entend un hurlement. Un hurlement de domination qui le vise est retenu, pour qu'il puisse y répondre.
     * Un hurlement d'appartenance de sa propre meute reçoit toujours une réponse ; celui d'une autre meute en reçoit une
     * seulement si la probabilité est dans la chance de réponse. On ne répond jamais à une réponse.
     *
     * @param howl le hurlement entendu
     * @param otherPackResponseProbability la valeur comparée à la chance de répondre à une autre meute
     */
    public void onHowlHeard(Howl howl, double otherPackResponseProbability) {
        super.onHowlHeard(howl);
        if (howl == null || howl.getEmitter() == this) {
            return;
        }
        if (howl.getType() == Howl.Type.DOMINATION && howl.getTarget() == this) {
            recordDominationChallengeFrom(howl.getEmitter());
            return;
        }
        if (howl.isResponse() || !canHowl() || isSolitary()) {
            return;
        }
        if (howl.getType() != Howl.Type.PACK_AFFILIATION) {
            return;
        }
        Pack emitterPack = howl.getEmitter().getPack();
        if (emitterPack == null) {
            return;
        }
        if (this.pack == emitterPack) {
            emitHowl(Howl.Type.PACK_AFFILIATION, howl.getEmitter(), true);
        } else {
            double effectiveChance = (howl.getEmitter().getOtherPackHowlResponseChance() != 0.5d)
                    ? howl.getEmitter().getOtherPackHowlResponseChance()
                    : this.otherPackHowlResponseChance;
            if (effectiveChance > 0.0d && otherPackResponseProbability <= effectiveChance) {
                emitHowl(Howl.Type.PACK_AFFILIATION, howl.getEmitter(), true);
            }
        }
    }

    /**
     * Seuls les loups-garous oméga, ou ceux qui ont essayé de devenir le mâle alpha
     * (et qui ne font pas partie du couple alpha en place) peuvent partir pour devenir solitaires.
     *
     * @return vrai si le loup-garou peut quitter sa meute
     */
    public boolean canDisperse() {
        if (pack == null) {
            return false;
        }
        if (pack.getAlphaCouple() != null
                && (this == pack.getAlphaCouple().getMaleAlpha() || this == pack.getAlphaCouple().getFemaleAlpha())) {
            return false;
        }
        return dominationRank == HierarchyRank.OMEGA || attemptedToBecomeMaleAlpha;
    }

    /**
     * Quitte sa meute pour devenir un loup-garou solitaire, sans rang.
     * Il reste dans le lieu de son ancienne meute, en tant que loup-garou solitaire.
     *
     * @throws IllegalStateException si le loup-garou n'a pas le droit de partir
     */
    public void disperse() {
        if (dispersedSolitary && isSolitary()) {
            return;
        }
        if (!canDisperse()) {
            throw new IllegalStateException(
                    "Only omega werewolves or werewolves who attempted to become alpha male can disperse"
            );
        }
        Pack formerPack = this.pack;
        Place formerPlace = formerPack.getPlace();
        if (getCurrentBuilding() != null) {
            leaveBuilding();
        }
        formerPack.deleteWerewolf(this);
        this.dominationRank = null;
        this.attemptedToBecomeMaleAlpha = false;
        this.dispersedSolitary = true;
        if (formerPlace != null) {
            formerPlace.addSolitaryWerewolf(this);
        }
    }

    /**
     * Quitte sa meute pour devenir solitaire et part vers {@code destination}.
     *
     * @param destination le lieu où ce loup-garou solitaire s'installe
     * @return la nouvelle {@link Pack} si un loup-garou solitaire de l'autre sexe a été rencontré dans un lieu libre,
     *         sinon {@code null}
     * @throws IllegalArgumentException si la destination est null
     * @throws IllegalStateException si le loup-garou n'a pas le droit de partir
     */
    public Pack disperse(Place destination) {
        if (destination == null) {
            throw new IllegalArgumentException("Destination place cannot be null");
        }
        disperse();
        return moveToPlace(destination);
    }

    /**
     * Déplace ce loup-garou solitaire vers un autre {@link Place}.
     * Si un loup-garou solitaire de l'autre sexe est déjà à {@code destination} et qu'il n'y a pas de meute,
     * ils forment une nouvelle {@link Pack} et ne sont plus solitaires.
     *
     * @param destination le lieu d'arrivée
     * @return la nouvelle {@link Pack} si une meute a été créée, sinon {@code null}
     * @throws IllegalStateException si le loup-garou n'est pas solitaire
     * @throws IllegalArgumentException si la destination est null
     */
    public Pack moveToPlace(Place destination) {
        if (!isSolitary()) {
            throw new IllegalStateException("Only solitary werewolves can move independently to another place");
        }
        if (destination == null) {
            throw new IllegalArgumentException("Destination place cannot be null");
        }
        if (getCurrentBuilding() != null && getCurrentBuilding().getPlace() != destination) {
            leaveBuilding();
        }
        this.dominationRank = null;
        this.dispersedSolitary = true;
        return destination.addSolitaryWerewolf(this);
    }

    /**
     * Fait quitter son lieu à ce loup-garou solitaire.
     *
     * @throws IllegalStateException si le loup-garou n'est pas solitaire ou n'est dans aucun lieu
     */
    public void leavePlace() {
        if (!isSolitary() || currentPlace == null) {
            throw new IllegalStateException("This solitary werewolf is not in any place");
        }
        currentPlace.removeSolitaryWerewolf(this);
    }

    /**
     * Rencontre un autre loup-garou solitaire de l'autre sexe dans le même lieu : ensemble, ils fondent une nouvelle meute.
     *
     * @param other l'autre loup-garou solitaire
     * @return la nouvelle meute
     * @throws IllegalArgumentException si l'autre loup-garou est null, lui-même ou du même sexe
     * @throws IllegalStateException si l'un d'eux n'est pas solitaire, s'ils ne sont pas dans le même lieu,
     *         ou si le lieu a déjà une meute
     */
    public Pack meet(Werewolf other) {
        if (other == null || other == this) {
            throw new IllegalArgumentException("A werewolf must meet another werewolf");
        }
        if (!this.isSolitary() || !other.isSolitary()) {
            throw new IllegalStateException("Both werewolves must be solitary to form a new pack");
        }
        if (this.getSex() == other.getSex()) {
            throw new IllegalArgumentException("A new pack can only be formed between a solitary male and a solitary female");
        }
        if (this.currentPlace == null || this.currentPlace != other.currentPlace) {
            throw new IllegalStateException("Both solitary werewolves must be at the same place");
        }
        if (this.currentPlace.hasPack()) {
            throw new IllegalStateException("Cannot form a new pack in a place that already has a pack");
        }
        return this.currentPlace.formPackFromSolitaryPair(this, other);
    }

    /**
     * Donne le lieu du loup-garou : le lieu de sa meute, ou son propre lieu s'il est solitaire.
     *
     * @return le lieu, ou null
     */
    public Place getCurrentPlace() {
        return pack != null ? pack.getPlace() : currentPlace;
    }

    /**
     * Enregistre le lieu du loup-garou solitaire. Le lieu l'appelle quand il accueille ou retire le loup-garou.
     *
     * @param place le nouveau lieu, ou null
     */
    public void assignCurrentPlace(Place place) {
        this.currentPlace = place;
    }

    /**
     * Prépare le loup-garou à rejoindre une meute : il quitte son lieu de solitaire.
     */
    public void prepareToJoinPack() {
        if (this.currentPlace != null) {
            Place previousPlace = this.currentPlace;
            this.currentPlace = null;
            previousPlace.removeSolitaryWerewolf(this);
        }
        this.dispersedSolitary = false;
        this.attemptedToBecomeMaleAlpha = false;
    }

    /**
     * Indique si c'est la saison des amours pour le loup-garou ou sa meute.
     *
     * @return vrai pendant la saison des amours
     */
    public boolean isInMatingSeason() {
        return inMatingSeason || (pack != null && pack.isMatingSeason());
    }

    /**
     * Ouvre ou ferme la saison des amours pour le loup-garou.
     *
     * @param inMatingSeason vrai pour l'ouvrir, faux pour la fermer
     */
    public void setInMatingSeason(boolean inMatingSeason) {
        this.inMatingSeason = inMatingSeason;
    }

    /**
     * Donne la meute du loup-garou.
     *
     * @return la meute, ou null s'il est solitaire
     */
    public Pack getPack() {
        return pack;
    }

    /**
     * Change la meute du loup-garou. La meute l'appelle quand elle ajoute ou retire le loup-garou.
     *
     * @param pack la nouvelle meute, ou null
     */
    public void setPack(Pack pack) {
        this.pack = pack;
    }

    /**
     * Déduit la catégorie d'âge de l'âge : jeune jusqu'à 18 ans, adulte jusqu'à 50, vieux au-dessus.
     */
    private void updateAgeCategory() {
        int age = getAge();
        if (age <= 18) {
            categoryAge = CategoryAge.YOUNG;
        } else if (age <= 50) {
            categoryAge = CategoryAge.ADULT;
        } else {
            categoryAge = CategoryAge.OLD;
        }
    }

    /**
     * Les catégories d'âge d'un loup-garou : YOUNG (jeune), OLD (vieux) et ADULT (adulte).
     */
    private static enum CategoryAge {
        YOUNG, OLD, ADULT
    }

    /**
     * Donne le rang du loup-garou dans sa meute.
     *
     * @return le rang, ou null s'il n'en a pas
     */
    public HierarchyRank getDominationRank() {
        return dominationRank;
    }

    /**
     * Donne l'impétuosité du loup-garou.
     *
     * @return l'impétuosité
     */
    public float getFactorImpetuousness() {
        return impulseFactor;
    }

    /**
     * Retransforme en loup un humain temporaire.
     *
     * @throws IllegalArgumentException si le loup-garou est déjà un loup ou un humain définitif
     */
    public void wolfTransformation() {
        if (transformationState != TransformationState.WOLF && transformationState != TransformationState.DEFINITIVE_HUMAN)
            transformationState = TransformationState.WOLF;
        else throw new IllegalArgumentException("A werewolf or a definitive human cannot turn into a werewolf");
    }

    /**
     * Transforme le loup en humain. Si la probabilité est dans la chance d'une transformation définitive,
     * il devient humain pour toujours : il est considéré comme mort et quitte sa meute. Sinon, il est humain pour un temps.
     *
     * @param probability la valeur comparée à la chance d'une transformation définitive
     * @throws IllegalArgumentException si le loup-garou est déjà un humain
     */
    public void humanTransformation(double probability) {
        if (transformationState != TransformationState.TEMPORARY_HUMAN && transformationState != TransformationState.DEFINITIVE_HUMAN) {
            if (probability <= humanTransformationChance) alive = false;
            if (alive)
                transformationState = TransformationState.TEMPORARY_HUMAN;
            else {
                transformationState = TransformationState.DEFINITIVE_HUMAN;
                if (pack != null) {
                    pack.deleteWerewolf(this);
                } else {
                    setDominationRank(null);
                }
            }
        } else throw new IllegalArgumentException("A definitive human or a temporary human cannot turn into a human");
    }

    /**
     * Change le rang du loup-garou.
     *
     * @param dominationRank le nouveau rang, ou null
     * @throws IllegalStateException si un loup-garou solitaire reçoit un rang
     */
    public void setDominationRank(HierarchyRank dominationRank) {
        if (dispersedSolitary && dominationRank != null) {
            throw new IllegalStateException("A solitary werewolf cannot have a hierarchy rank");
        }
        this.dominationRank = dominationRank;
    }

    /**
     * Les formes d'un loup-garou : TEMPORARY_HUMAN (humain temporaire), WOLF (loup) et DEFINITIVE_HUMAN (humain définitif).
     */
    public enum TransformationState {
        TEMPORARY_HUMAN, WOLF, DEFINITIVE_HUMAN
    }

    /**
     * Donne le facteur de domination.
     *
     * @return le facteur de domination
     */
    public float getDominanceFactor() {
        return dominanceFactor;
    }

    /**
     * Baisse le facteur de domination de 1. Sous le seuil, le loup-garou perd un rang.
     */
    public void decreaseDominanceFactor() {
        --dominanceFactor;
        if (isBelowRelegationThreshold()) relegation();
    }

    /**
     * Monte le facteur de domination de 1.
     */
    private void increaseDominanceFactor() {
        ++dominanceFactor;
    }

    /**
     * Échange son rang avec un autre loup-garou, si l'autre a un meilleur rang.
     *
     * @param w l'autre loup-garou
     */
    public void tradeBestRank(Werewolf w) {
        if (!HierarchyRank.compareHierarchy(this.dominationRank, w.getDominationRank())) {
            HierarchyRank tmp = this.dominationRank;
            this.dominationRank = w.getDominationRank();
            w.setDominationRank(tmp);
        }
    }

    /**
     * Change l'impétuosité.
     *
     * @param impulseFactor la nouvelle impétuosité
     */
    public void setFactorImpetuousness(float impulseFactor) {
        this.impulseFactor = impulseFactor;
    }

    /**
     * Change le facteur de domination.
     *
     * @param dominanceFactor le nouveau facteur de domination
     */
    public void setDominanceFactor(float dominanceFactor) {
        this.dominanceFactor = dominanceFactor;
    }

    /**
     * Donne la chance qu'une transformation en humain soit définitive.
     *
     * @return la chance, de 0 à 1
     */
    public double getHumanTransformationChance() {
        return humanTransformationChance;
    }

    /**
     * Donne la forme actuelle du loup-garou.
     *
     * @return la forme
     */
    public TransformationState getTransformationState() {
        return transformationState;
    }

    /**
     * Décrit le loup-garou : nom, âge, sexe, catégorie d'âge, facteurs, rang, meute, forme et vie.
     *
     * @return le loup-garou sous forme de texte
     */
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Werewolf{");
        stringBuilder.append("name=" + getName());
        stringBuilder.append(", age=" + getAge());
        stringBuilder.append(", sex=" + getSex());
        stringBuilder.append(", categoryAge=" + categoryAge);
        stringBuilder.append(", dominanceFactor=" + dominanceFactor);
        stringBuilder.append(", impulseFactor=" + impulseFactor);
        stringBuilder.append(", dominationRank=" + (dominationRank == null ? "none" : dominationRank.getValue()));
        stringBuilder.append(", pack=");
        stringBuilder.append(pack == null ? "loneWolf" : pack.getPackName());
        stringBuilder.append(", humanTransformationChance=" + humanTransformationChance);
        stringBuilder.append(", transformationState=" + transformationState);
        stringBuilder.append(", alive=" + alive + '}');
        return stringBuilder.toString();
    }

    /**
     * Indique si le facteur de domination est au seuil de rétrogradation ou en dessous.
     *
     * @return vrai si le loup-garou doit perdre un rang
     */
    public boolean isBelowRelegationThreshold() {
        return dominanceFactor <= RELEGATION_THRESHOLD;
    }

    /**
     * Fait perdre un rang au loup-garou, et remet son facteur de domination à sa valeur de départ.
     * Un oméga, ou le dernier loup-garou de son sexe à avoir ce rang, ne perd pas son rang.
     *
     * @return vrai si le loup-garou a perdu un rang
     */
    public boolean relegation() {
        if (pack == null || this.getDominationRank() == null) return false;

        if (pack.isLastWerewolfRankANDsex(this) || this.getDominationRank() == HierarchyRank.OMEGA)
            return false;
        else if (HierarchyRank.values()[this.getDominationRank().ordinal() + 1] == HierarchyRank.OMEGA) {
            pack.passOmega(this);
            setDominanceFactor(DEFAULT_DOMINANCE_FACTOR);
        } else {
            setDominationRank(HierarchyRank.values()[this.getDominationRank().ordinal() + 1]);
            setDominanceFactor(DEFAULT_DOMINANCE_FACTOR);
        }
        return true;
    }

    /**
     * Indique si le loup-garou peut dominer un autre membre : il doit être au moins aussi impétueux,
     * la cible ne doit pas être la femelle alpha, et une femelle ne peut pas dominer le mâle alpha.
     *
     * @param werewolf le loup-garou à dominer
     * @return vrai si la domination est possible
     */
    private boolean canDominate(Werewolf werewolf) {
        boolean canDominate = false;
        if (pack != null && this.impulseFactor >= werewolf.getFactorImpetuousness()
                && pack.getAlphaCouple().getFemaleAlpha() != werewolf
                && !((this.getSex() == Sex.FEMALE) && werewolf == pack.getAlphaCouple().getMaleAlpha())) {
            canDominate = true;
        }

        return canDominate;
    }

    /**
     * Essaie de dominer un autre membre de sa meute, avec une chance au hasard de quitter la meute après un échec.
     *
     * @param werewolf le loup-garou à dominer
     * @throws IllegalArgumentException si la domination échoue
     */
    public void attemptDomination(Werewolf werewolf) {
        attemptDomination(werewolf, new Random().nextDouble());
    }

    /**
     * Essaie de dominer un autre membre de sa meute. En cas de réussite, les facteurs changent, les rangs peuvent être échangés,
     * et dominer le mâle alpha forme un nouveau couple alpha. Un mâle qui échoue à dominer le mâle alpha
     * peut quitter la meute, si la probabilité est dans sa chance de départ.
     *
     * @param werewolf le loup-garou à dominer
     * @param probability la valeur comparée à la chance de départ
     * @throws IllegalArgumentException si la domination échoue
     */
    public void attemptDomination(Werewolf werewolf, double probability) {
        if (pack == null) return;
        boolean triedToBecomeMaleAlpha = this.getSex() == Sex.MALE
                && pack.getAlphaCouple() != null
                && werewolf == pack.getAlphaCouple().getMaleAlpha();
        if (triedToBecomeMaleAlpha) {
            this.attemptedToBecomeMaleAlpha = true;
        }
        if (!canDominate(werewolf)) {
            if (triedToBecomeMaleAlpha && probability <= solitaryDispersionChance) {
                disperse();
            }
            throw new IllegalArgumentException("Domination attempt failed");
        }

        if (this.impulseFactor >= werewolf.getFactorImpetuousness()) {
            werewolf.decreaseDominanceFactor();
            this.increaseDominanceFactor();
            tradeBestRank(werewolf);
            if (this.getSex() == Sex.MALE && werewolf == pack.getAlphaCouple().getMaleAlpha()) {
                pack.newAlphaCouple(this, werewolf);
            }
            pack.updateRelegations();
        } else {
            this.decreaseDominanceFactor();
        }
    }

    /**
     * Se comporte en être fantastique : sa magie augmente. Seul un loup-garou vivant sous forme de loup le peut.
     */
    @Override
    public void doFantasticThings() {
        if (canHowl()) {
            increaseMagicLevel();
        }
    }

    /**
     * Émet le son du loup-garou : il hurle sous forme de loup et parle sous forme humaine.
     *
     * @return le son
     */
    @Override
    public String sound() {
        return canHowl() ? getName() + " howls" : getName() + " speaks";
    }

    /**
     * Retient qu'un loup-garou lui a envoyé un hurlement de domination, pour pouvoir y répondre.
     *
     * @param challenger le loup-garou qui veut le dominer
     */
    void recordDominationChallengeFrom(Werewolf challenger) {
        if (challenger != null && challenger != this) {
            pendingDominationChallengers.add(challenger);
        }
    }

    /**
     * Permet à un loup-garou d'une autre meute de répondre lui-même à un premier hurlement d'appartenance entendu,
     * sans déclencher de chaîne de réponses sans fin.
     *
     * @param heardHowl le hurlement d'appartenance à la meute entendu
     * @return le hurlement de réponse
     * @throws IllegalArgumentException si le hurlement n'est pas un premier hurlement d'appartenance d'un autre loup-garou
     * @throws IllegalStateException si le loup-garou ne peut pas hurler ou est solitaire
     */
    public Howl respondToPackAffiliation(Howl heardHowl) {
        if (heardHowl == null || heardHowl.getType() != Howl.Type.PACK_AFFILIATION) {
            throw new IllegalArgumentException("Can only respond to a pack affiliation howl");
        }
        if (heardHowl.isResponse()) {
            throw new IllegalArgumentException("Cannot respond to a response howl (no recursion allowed)");
        }
        if (!canHowl()) {
            throw new IllegalStateException("Only a living werewolf in wolf form can howl");
        }
        if (isSolitary()) {
            throw new IllegalStateException("A solitary werewolf cannot howl pack affiliation");
        }
        if (heardHowl.getEmitter() == this) {
            throw new IllegalArgumentException("A werewolf cannot respond to its own howl");
        }
        return emitHowl(Howl.Type.PACK_AFFILIATION, heardHowl.getEmitter(), true);
    }

    /**
     * Émet un hurlement de domination vers {@code target} (lié aux règles de domination et de soumission).
     *
     * @param target le loup-garou à dominer
     * @return le hurlement de domination
     * @throws IllegalArgumentException si la cible est null ou lui-même
     * @throws IllegalStateException si le loup-garou ne peut pas hurler
     */
    public Howl howlDomination(Werewolf target) {
        return howlDomination(target, new Random().nextDouble());
    }

    /**
     * Version déterministe de {@link #howlDomination(Werewolf)} qui donne la probabilité de départ en solitaire
     * si un mâle échoue à dominer le mâle alpha de la meute.
     * Dans la même meute, la cible répond par un hurlement de soumission si la domination réussit,
     * ou par un hurlement d'agressivité si elle échoue.
     *
     * @param target le loup-garou à dominer
     * @param dispersionProbability la valeur comparée à la chance de départ
     * @return le hurlement de domination
     * @throws IllegalArgumentException si la cible est null ou lui-même
     * @throws IllegalStateException si le loup-garou ne peut pas hurler
     */
    public Howl howlDomination(Werewolf target, double dispersionProbability) {
        if (!canHowl()) {
            throw new IllegalStateException("Only a living werewolf in wolf form can howl");
        }
        if (target == null || target == this) {
            throw new IllegalArgumentException("Domination howl must target another werewolf");
        }

        Howl dominationHowl = emitHowl(Howl.Type.DOMINATION, target, false);
        target.recordDominationChallengeFrom(this);

        if (this.pack != null && this.pack == target.getPack()) {
            boolean triedToBecomeMaleAlpha = this.getSex() == Sex.MALE
                    && pack.getAlphaCouple() != null
                    && target == pack.getAlphaCouple().getMaleAlpha();
            if (triedToBecomeMaleAlpha) {
                this.attemptedToBecomeMaleAlpha = true;
            }

            if (canDominate(target)) {
                target.decreaseDominanceFactor();
                this.increaseDominanceFactor();
                tradeBestRank(target);
                if (triedToBecomeMaleAlpha) {
                    pack.newAlphaCouple(this, target);
                }
                pack.updateRelegations();
                if (target.canHowl()) {
                    target.howlSubmission(this);
                }
            } else {
                this.decreaseDominanceFactor();
                if (target.canHowl()) {
                    target.howlAggression(this);
                }
                if (triedToBecomeMaleAlpha && dispersionProbability <= solitaryDispersionChance) {
                    disperse();
                }
            }
        }

        return dominationHowl;
    }

    /**
     * Émet un hurlement de soumission en réponse à un hurlement de domination de {@code dominantWerewolf}.
     *
     * @param dominantWerewolf le loup-garou qui l'a dominé
     * @return le hurlement de soumission
     * @throws IllegalArgumentException si le loup-garou dominant est null ou lui-même
     * @throws IllegalStateException si le loup-garou ne peut pas hurler ou n'a reçu aucun hurlement de domination de sa part
     */
    public Howl howlSubmission(Werewolf dominantWerewolf) {
        if (!canHowl()) {
            throw new IllegalStateException("Only a living werewolf in wolf form can howl");
        }
        if (dominantWerewolf == null || dominantWerewolf == this) {
            throw new IllegalArgumentException("Submission howl must address another werewolf");
        }
        if (!pendingDominationChallengers.remove(dominantWerewolf)) {
            throw new IllegalStateException("Submission howl can only be emitted in response to a domination howl");
        }
        return emitHowl(Howl.Type.SUBMISSION, dominantWerewolf, true);
    }

    /**
     * Émet un hurlement d'agressivité, soit en réponse à un hurlement de domination de {@code target},
     * soit vers un loup-garou oméga ({@link HierarchyRank#OMEGA}).
     *
     * @param target le loup-garou visé par le hurlement
     * @return le hurlement d'agressivité
     * @throws IllegalArgumentException si la cible est null, lui-même, ou ni un challenger ni un oméga
     * @throws IllegalStateException si le loup-garou ne peut pas hurler
     */
    public Howl howlAggression(Werewolf target) {
        if (!canHowl()) {
            throw new IllegalStateException("Only a living werewolf in wolf form can howl");
        }
        if (target == null || target == this) {
            throw new IllegalArgumentException("Aggression howl must target another werewolf");
        }
        boolean inResponseToDomination = pendingDominationChallengers.remove(target);
        boolean towardsOmega = target.getDominationRank() == HierarchyRank.OMEGA;
        if (!inResponseToDomination && !towardsOmega) {
            throw new IllegalArgumentException(
                    "Aggression howl can only be emitted in response to a domination howl or towards an omega werewolf"
            );
        }
        return emitHowl(Howl.Type.AGGRESSION, target, inResponseToDomination);
    }
}
