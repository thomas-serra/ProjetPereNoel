package src.characters.creatures;

import src.buildings.Building;
import src.buildings.Chalet;
import src.buildings.Enclosure;
import src.buildings.PostOffice;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.characters.humanoids.Humanoids;
import src.events.Howl;
import src.events.HowlChannel;
import src.village.Place;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Werewolf extends Creature {
    private CategoryAge categoryAge;
    private static final float DEFAULT_DOMINANCE_FACTOR = 50f;
    private static final float RELEGATION_THRESHOLD = 0;
    private float dominanceFactor = DEFAULT_DOMINANCE_FACTOR;
    private HierarchyRank dominationRank;
    private float impulseFactor;
    private Pack pack;
    private double humanTransformationChance = 0.3d;
    private double solitaryDispersionChance = 0.3d;
    private double otherPackHowlResponseChance = 0.5d;
    private TransformationState transformationState = TransformationState.WOLF;

    private boolean alive = true;
    private boolean inMatingSeason = false;
    private boolean attemptedToBecomeMaleAlpha = false;
    private boolean dispersedSolitary = false;
    private Place currentPlace;
    private final List<Howl> emittedHowls = new ArrayList<>();
    private final Set<Werewolf> pendingDominationChallengers = new HashSet<>();
    private static Double forcedOtherPackResponseProbability = null;

    public Werewolf(String name, Sex sex, int age) {
        super(name, sex, age);
        updateAgeCategory();
        affectImpulsiveness();
    }

    private void affectImpulsiveness() {
        setFactorImpetuousness((new Random()).nextFloat(1, 100));
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean canHowl() {
        return alive && transformationState == TransformationState.WOLF;
    }

    public boolean isSolitary() {
        return pack == null;
    }

    public boolean hasAttemptedToBecomeMaleAlpha() {
        return attemptedToBecomeMaleAlpha;
    }

    public double getSolitaryDispersionChance() {
        return solitaryDispersionChance;
    }

    public void setSolitaryDispersionChance(double solitaryDispersionChance) {
        if (solitaryDispersionChance < 0.0d || solitaryDispersionChance > 1.0d) {
            throw new IllegalArgumentException("Dispersion chance must be between 0.0 and 1.0");
        }
        this.solitaryDispersionChance = solitaryDispersionChance;
    }

    public double getOtherPackHowlResponseChance() {
        return otherPackHowlResponseChance;
    }

    public void setOtherPackHowlResponseChance(double otherPackHowlResponseChance) {
        if (otherPackHowlResponseChance < 0.0d || otherPackHowlResponseChance > 1.0d) {
            throw new IllegalArgumentException("Other pack howl response chance must be between 0.0 and 1.0");
        }
        this.otherPackHowlResponseChance = otherPackHowlResponseChance;
    }

    public List<Howl> getEmittedHowls() {
        return Collections.unmodifiableList(emittedHowls);
    }

    public Howl howl(Howl.Type type) {
        return howl(type, null);
    }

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

    public Howl howlPackAffiliation() {
        return howl(Howl.Type.PACK_AFFILIATION);
    }

    /**
     * Deterministic overload of {@link #howlPackAffiliation()} for controlling whether members of other packs respond.
     *
     * @param otherPackResponseProbability probability value in [0.0, 1.0] compared against response chance
     * @return the initial pack affiliation howl emitted by this werewolf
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

    private Howl emitHowl(Howl.Type type, Werewolf target, boolean response) {
        if (!canHowl()) {
            throw new IllegalStateException("Only an alive werewolf in wolf form can howl");
        }
        Howl howl = new Howl(type, this, target, response);
        emittedHowls.add(howl);
        HowlChannel.getInstance().broadcast(howl);
        return howl;
    }

    @Override
    public void onHowlHeard(Howl howl) {
        double roll = (forcedOtherPackResponseProbability != null)
                ? forcedOtherPackResponseProbability
                : new Random().nextDouble();
        onHowlHeard(howl, roll);
    }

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
     * Only omega werewolves or werewolves who attempted to become an alpha male
     * (and are not part of the active alpha couple) can disperse to become solitary.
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
     * Disperses from the current pack to become a rankless solitary werewolf.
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
     * Disperses from the current pack to become solitary and moves to {@code destination}.
     *
     * @param destination the place where this solitary werewolf relocates
     * @return the newly formed {@link Pack} if an opposite-sex solitary werewolf was met at an unoccupied place,
     *         or {@code null} otherwise
     */
    public Pack disperse(Place destination) {
        if (destination == null) {
            throw new IllegalArgumentException("Destination place cannot be null");
        }
        disperse();
        return moveToPlace(destination);
    }

    /**
     * Moves this solitary werewolf to another {@link Place}.
     * If an opposite-sex solitary werewolf is already at {@code destination} and there is no pack there,
     * they form a new {@link Pack} and are no longer solitary.
     *
     * @param destination the target place
     * @return the newly formed {@link Pack} if one was created, or {@code null} otherwise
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

    public void leavePlace() {
        if (!isSolitary() || currentPlace == null) {
            throw new IllegalStateException("This solitary werewolf is not in any place");
        }
        currentPlace.removeSolitaryWerewolf(this);
    }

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

    public Place getCurrentPlace() {
        return pack != null ? pack.getPlace() : currentPlace;
    }

    public void assignCurrentPlace(Place place) {
        this.currentPlace = place;
    }

    public void prepareToJoinPack() {
        if (this.currentPlace != null) {
            Place previousPlace = this.currentPlace;
            this.currentPlace = null;
            previousPlace.removeSolitaryWerewolf(this);
        }
        this.dispersedSolitary = false;
        this.attemptedToBecomeMaleAlpha = false;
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
        } else {
            categoryAge = CategoryAge.OLD;
        }
    }

    private static enum CategoryAge {
        YOUNG, OLD, ADULT
    }

    public HierarchyRank getDominationRank() {
        return dominationRank;
    }

    public float getFactorImpetuousness() {
        return impulseFactor;
    }

    public void wolfTransformation() {
        if (transformationState != TransformationState.WOLF && transformationState != TransformationState.DEFINITIVE_HUMAN)
            transformationState = TransformationState.WOLF;
        else throw new IllegalArgumentException("A werewolf or a definitive human cannot turn into a werewolf");
    }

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

    public void setDominationRank(HierarchyRank dominationRank) {
        if (dispersedSolitary && dominationRank != null) {
            throw new IllegalStateException("A solitary werewolf cannot have a hierarchy rank");
        }
        this.dominationRank = dominationRank;
    }

    public enum TransformationState {
        TEMPORARY_HUMAN, WOLF, DEFINITIVE_HUMAN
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
        if (!HierarchyRank.compareHierarchy(this.dominationRank, w.getDominationRank())) {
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

    public boolean isBelowRelegationThreshold() {
        return dominanceFactor <= RELEGATION_THRESHOLD;
    }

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
        attemptDomination(werewolf, new Random().nextDouble());
    }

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

    @Override
    public String sound() {
        return canHowl() ? getName() + " howls" : getName() + " speaks";
    }

    void recordDominationChallengeFrom(Werewolf challenger) {
        if (challenger != null && challenger != this) {
            pendingDominationChallengers.add(challenger);
        }
    }

    /**
     * Allows a werewolf from another pack to explicitly respond to a heard initial pack affiliation howl
     * without triggering any recursive chain of responses.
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
     * Emits a domination howl towards {@code target} (linked to domination and submission rules).
     */
    public Howl howlDomination(Werewolf target) {
        return howlDomination(target, new Random().nextDouble());
    }

    /**
     * Deterministic overload of {@link #howlDomination(Werewolf)} specifying the solitary dispersion probability
     * if a male werewolf fails to dominate the pack's alpha male.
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
     * Emits a submission howl in response to a domination howl from {@code dominantWerewolf}.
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
     * Emits an aggression howl either in response to a domination howl from {@code target}
     * or directed towards an omega ({@link HierarchyRank#OMEGA}) werewolf.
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

    @Override
    public boolean canDevour() {
        return alive && !isSleeping() && transformationState == TransformationState.WOLF;
    }

    @Override
    public double getDevourProbability(Humanoids victim) {
        if (victim == null || !victim.isAlive() || !canDevour()) {
            return 0.0d;
        }
        return victim.isSleeping() ? 1.0d : 0.70d;
    }

    /**
     * Checks whether this werewolf meets the conditions required to enter a building alongside humanoids:
     * <ul>
     *     <li>The building is open, not an enclosure, and has remaining capacity.</li>
     *     <li>The werewolf is alive, awake, and not locked inside a closed enclosure.</li>
     *     <li>If placed in the world, the building is in the same {@link Place} (or the werewolf is solitary).</li>
     *     <li>For restricted humanoid buildings ({@link Chalet}, {@link PostOffice}), either the werewolf is disguised
     *         in {@link TransformationState#TEMPORARY_HUMAN} form (matching {@link Chalet#getWelcomeSex()} for a chalet),
     *         or is in {@link TransformationState#WOLF} form while hungry or while all living humanoids inside are asleep.</li>
     * </ul>
     */
    public boolean canAccessHumanoidBuilding(Building building) {
        if (building == null || building.isClosed() || building instanceof Enclosure<?>) {
            return false;
        }
        if (!building.getLstCharacters().contains(this) && building.getNbCharacters() >= building.getCapacity()) {
            return false;
        }
        if (!alive || isSleeping() || transformationState == TransformationState.DEFINITIVE_HUMAN) {
            return false;
        }
        if (getCurrentBuilding() instanceof Enclosure<?> currentEnclosure
                && currentEnclosure.isClosed()
                && currentEnclosure != building) {
            return false;
        }
        Place myPlace = getCurrentPlace();
        Place buildingPlace = building.getPlace();
        if (myPlace != null && buildingPlace != null && myPlace != buildingPlace && !isSolitary()) {
            return false;
        }

        if (building instanceof Chalet chalet) {
            if (transformationState == TransformationState.TEMPORARY_HUMAN) {
                return getSex() == chalet.getWelcomeSex();
            }
            return transformationState == TransformationState.WOLF
                    && (isHungry() || hasOnlySleepingHumanoids(chalet));
        }
        if (building instanceof PostOffice) {
            if (transformationState == TransformationState.TEMPORARY_HUMAN) {
                return true;
            }
            return transformationState == TransformationState.WOLF
                    && (isHungry() || hasOnlySleepingHumanoids(building));
        }
        return true;
    }

    /**
     * Moves this werewolf into {@code building} alongside humanoids if the access conditions are met.
     */
    public void goToHumanoidBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        if (!canAccessHumanoidBuilding(building)) {
            throw new IllegalStateException(
                    "Conditions are not met for this werewolf to enter the humanoid building"
            );
        }
        enterBuilding(building);
    }

    private static boolean hasOnlySleepingHumanoids(Building building) {
        boolean foundSleepingHumanoid = false;
        for (src.characters.Character occupant : building.getLstCharacters()) {
            if (occupant instanceof Humanoids humanoid && humanoid.isAlive()) {
                if (!humanoid.isSleeping()) {
                    return false;
                }
                foundSleepingHumanoid = true;
            }
        }
        return foundSleepingHumanoid;
    }
}
