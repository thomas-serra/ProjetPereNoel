package src.characters.creatures.werewolfs;

import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.events.MatingSeason;
import src.village.Place;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

public class Pack {
    private Set<Werewolf> werewolfSet = new HashSet<>();
    private String packName;
    private AlphaCouple alphaCouple;
    private int nbWerewolfOmega;
    private Random randomValueHierarchy = new Random();
    private boolean matingSeason = false;
    private Colony colony;
    private Place place;

    public Pack(String packName, AlphaCouple alphaCouple) {
        this.packName = packName;
        this.alphaCouple = alphaCouple;
        addAlphaCouplePack(alphaCouple);
    }

    public Pack(String packName, AlphaCouple alphaCouple, Set<Werewolf> werewolfSet) {
        this(packName, alphaCouple);
        for(Werewolf w : werewolfSet) addWerewolf(w);
    }

    public Colony getColony() {
        return colony;
    }

    void assignColonyInternal(Colony colony) {
        this.colony = colony;
    }

    public Place getPlace() {
        return place;
    }

    public void setPlace(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("Place cannot be null");
        }
        if (place.getPack() == this) {
            this.place = place;
            return;
        }
        place.addPack(this);
    }

    public void leavePlace() {
        if (this.place == null) {
            throw new IllegalStateException("This pack is not in any place");
        }
        Place previous = this.place;
        this.place = null;
        if (previous.getPack() == this) {
            previous.removePack();
        }
    }

    public void moveToPlace(Place destination) {
        if (destination == null) {
            throw new IllegalArgumentException("Destination place cannot be null");
        }
        if (destination == this.place) {
            return;
        }
        if (destination.hasPack()) {
            throw new IllegalArgumentException("There is already a pack in this place");
        }
        if (destination.getZone() != null) {
            Colony destinationColony = destination.getZone().getColony();
            if (destinationColony != null && this.colony != null && this.colony != destinationColony) {
                throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
            }
        }
        if (this.place != null) {
            leavePlace();
        }
        destination.addPack(this);
    }

    public boolean isMatingSeason() {
        return matingSeason;
    }

    public void setMatingSeason(boolean matingSeason) {
        this.matingSeason = matingSeason;
        for (Werewolf w : werewolfSet) {
            w.setInMatingSeason(matingSeason);
        }
    }

    public MatingSeason startMatingSeason() {
        MatingSeason event = MatingSeason.start();
        setMatingSeason(true);
        return event;
    }

    public MatingSeason endMatingSeason() {
        MatingSeason event = MatingSeason.end();
        setMatingSeason(false);
        return event;
    }

    public boolean isLastWerewolfRankANDsex(Werewolf werewolf) {
        boolean isLastRank = true;

        for (Werewolf w :werewolfSet) {
            if(w != werewolf && werewolf.getSex() == w.getSex() && werewolf.getDominationRank() == w.getDominationRank())
                return false;
        }
        return isLastRank;
    }
    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    public void addWerewolf(Werewolf werewolf) {

        if(werewolfSet.contains(werewolf)) return;
        if (place != null) {
            place.validateCharacterCapacity(werewolf);
        }

        if (werewolf.getPack() != null) {
            Pack formerWerewolfPack = werewolf.getPack();
            formerWerewolfPack.deleteWerewolf(werewolf);
            System.out.println("The werewolf " + werewolf.getName() + " is no longer part of " + formerWerewolfPack.getPackName());
        }

        werewolf.prepareToJoinPack();
        werewolfSet.add(werewolf);
        werewolf.setPack(this);

        if (werewolf.equals(alphaCouple.getMaleAlpha()) || werewolf.equals(alphaCouple.getFemaleAlpha()))
            return;

        if (nbWerewolfOmega == 0) {
            passOmega(werewolf);
        }
        else {
            HierarchyRank werewolfRandomRank = HierarchyRank.values()[randomValueHierarchy.nextInt(1, HierarchyRank.values().length)];
            if (werewolfRandomRank == HierarchyRank.OMEGA) passOmega(werewolf);
            else werewolf.setDominationRank(werewolfRandomRank);
        }
        updateRelegations();

    }

    public float averageImpetuousness() {
        return averageImpetuousness(null);
    }

    public float averageImpetuousness(Werewolf excludedWerewolf) {
        int cnt = 0 ;
        float average = 0;

        for(Werewolf w : werewolfSet) {
            if(w == excludedWerewolf) continue;
            ++cnt;
            average += w.getFactorImpetuousness();
        }
        if (cnt == 0) throw new RuntimeException();

        return average/cnt;
    }

    private void addAlphaCouplePack(AlphaCouple alphaCouple) {
        addWerewolf(alphaCouple.getFemaleAlpha());
        addWerewolf(alphaCouple.getMaleAlpha());
    }

    public void deleteWerewolf(Werewolf werewolf) {
        if (werewolf.getDominationRank() == HierarchyRank.OMEGA) {
            --nbWerewolfOmega;
        }
        werewolfSet.remove(werewolf);
        werewolf.setPack(null);
        werewolf.setDominationRank(null);
        checkNbOmega();
    }
    public void passOmega(Werewolf werewolf) {
        ++nbWerewolfOmega;
        werewolf.setDominationRank(HierarchyRank.OMEGA);
        werewolf.setFactorImpetuousness(randomValueHierarchy.nextFloat()*averageImpetuousness(werewolf));
    }

    public void checkNbOmega() {
        if (nbWerewolfOmega == 0 && werewolfSet.size() > 2) {
            Iterator<Werewolf> it = werewolfSet.iterator();
            Werewolf w = null;
            for(Werewolf tmp;it.hasNext();) {
                tmp = it.next();
                if (tmp.getDominationRank() == HierarchyRank.ALPHA) continue;
                if(w == null) w = tmp;
                else if ( !HierarchyRank.compareHierarchy(tmp.getDominationRank(),w.getDominationRank())) w = tmp;
            }
            if(w != null) {
                passOmega(w);
            }
        }
    }

    public String getPackName() {

        return packName;
    }

    public void showFeaturesWerewolves() {
       for(Werewolf w : werewolfSet) {
           System.out.println(w.toString());
       }
    }

    public Set<Werewolf> getWerewolfSet() {
        return werewolfSet;
    }

    public void setWerewolfSet(Set<Werewolf> werewolfSet) {
        this.werewolfSet = werewolfSet;
    }
    public Werewolf chooseNewWerewolfAlpha() {
        Iterator<Werewolf> werewolfIterator = werewolfSet.iterator();
        Werewolf newFemaleAlpha = null;
        for(Werewolf tmp;werewolfIterator.hasNext();) {
            tmp = werewolfIterator.next();
            if (tmp.getSex() != Sex.FEMALE) continue;
            if(newFemaleAlpha != null) {
                newFemaleAlpha = newFemaleAlpha.getFactorImpetuousness() < tmp.getFactorImpetuousness()
                        ? tmp : newFemaleAlpha;
            }
            else newFemaleAlpha = tmp;
        }
        if (newFemaleAlpha == null)
            throw new IllegalArgumentException("There are no females left");
        return newFemaleAlpha;
    }

    public boolean checkBetaRemaining() {
        for(Werewolf w : werewolfSet) {
            if(w.getDominationRank() == HierarchyRank.BETA) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Pack{" +
                "werewolfSet=" + werewolfSet +
                ", packName='" + packName + '\'' +
                '}';
    }

    public void updateRelegations() {
        boolean remainsToBeRelegated = false;
        do {
            remainsToBeRelegated = false;
            for (Werewolf w : werewolfSet) {
                if (w.isBelowRelegationThreshold() && w.relegation())
                    remainsToBeRelegated = true;
            }
        } while (remainsToBeRelegated);
    }

    public void addABaby(Werewolf werewolf) {
        if(werewolf.getAge() != 0)
            throw new IllegalArgumentException("This is not a baby");
        if (place != null) {
            place.validateCharacterCapacity(werewolf);
        }
        werewolfSet.add(werewolf);
        werewolf.setPack(this);
        updateRelegations();
    }
    public void newAlphaCouple(Werewolf newMaleAlpha, Werewolf oldMaleAlpha) {

        Werewolf newFemaleAlpha = chooseNewWerewolfAlpha();

        if(newFemaleAlpha.getDominationRank() == HierarchyRank.OMEGA) --nbWerewolfOmega;


        if (this.getAlphaCouple().getFemaleAlpha() != newFemaleAlpha) {
            Werewolf oldFemaleAlpha = this.getAlphaCouple().getFemaleAlpha();
            if(oldMaleAlpha.getDominationRank() == HierarchyRank.OMEGA) ++nbWerewolfOmega;
            oldFemaleAlpha.setDominationRank(oldMaleAlpha.getDominationRank());
            newFemaleAlpha.setDominationRank(HierarchyRank.ALPHA);
        }
        checkNbOmega();
        this.alphaCouple = new AlphaCouple(newMaleAlpha, newFemaleAlpha);
    }
    public static class AlphaCouple {
        private Werewolf maleAlpha;
        private Werewolf femaleAlpha;

        public AlphaCouple(Werewolf maleAlpha, Werewolf femaleAlpha) {
            if (maleAlpha.getDominationRank() != HierarchyRank.ALPHA || (maleAlpha.getSex() != Sex.MALE || femaleAlpha.getSex() != Sex.FEMALE))
                throw new IllegalArgumentException("The alpha couple cannot be formed");
            this.maleAlpha = maleAlpha;
            this.femaleAlpha = femaleAlpha;
        }


        public Werewolf getMaleAlpha() {
            return maleAlpha;
        }

        public Werewolf getFemaleAlpha() {
            return femaleAlpha;
        }

        public void reproduction() {
            if (maleAlpha.getPack() == null)
                throw new IllegalArgumentException("Reproduction cannot take place");
            if (!maleAlpha.isInMatingSeason() || !femaleAlpha.isInMatingSeason())
                throw new IllegalStateException("Werewolves can only reproduce during the mating season");
            boolean presenceOfBetaWerewolf = maleAlpha.getPack().checkBetaRemaining();
            Random random = new Random();
            int nbBabies = random.nextInt(1,8);
            for (int i = 0 ;i < nbBabies;++i) {
                Sex sex = random.nextBoolean() ? Sex.FEMALE : Sex.MALE;
                Werewolf babyWerewolf = new Werewolf(getMaleAlpha().getName() + " son" + i,sex,0);
                if(!presenceOfBetaWerewolf)
                    babyWerewolf.setDominationRank(HierarchyRank.BETA);
                else
                    babyWerewolf.setDominationRank(HierarchyRank.GAMMA);
                femaleAlpha.getPack().addABaby(babyWerewolf);
            }

        }
        @Override
        public String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("AlphaCouple{");
            stringBuilder.append("maleAlpha=" + maleAlpha);
            stringBuilder.append(", femaleAlpha=" + femaleAlpha + '}');
            return stringBuilder.toString();
        }
    }
}


