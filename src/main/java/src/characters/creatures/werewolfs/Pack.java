package src.characters.creatures.werewolfs;

import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.events.MatingSeason;
import src.village.Place;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

/**
 * Meute de loups-garous, dirigée par un couple alpha (un mâle et une femelle de rang ALPHA).
 * Chaque membre a un rang dans la hiérarchie, de ALPHA à OMEGA ; la meute garde toujours au moins un oméga
 * quand elle a plus de deux membres. Une meute vit dans un seul lieu et appartient à au plus une colonie.
 */
public class Pack {

    /**
     * Membres de la meute.
     */
    private Set<Werewolf> werewolfSet = new HashSet<>();

    /**
     * Nom de la meute.
     */
    private String packName;

    /**
     * Couple alpha qui dirige la meute.
     */
    private AlphaCouple alphaCouple;

    /**
     * Nombre de membres de rang OMEGA.
     */
    private int nbWerewolfOmega;

    /**
     * Générateur aléatoire utilisé pour donner un rang à un nouveau membre.
     */
    private Random randomValueHierarchy = new Random();

    /**
     * Vrai pendant la saison des amours.
     */
    private boolean matingSeason = false;

    /**
     * Colonie de la meute, ou null.
     */
    private Colony colony;

    /**
     * Lieu où vit la meute, ou null.
     */
    private Place place;

    /**
     * Crée une meute dont les premiers membres sont son couple alpha.
     *
     * @param packName le nom de la meute
     * @param alphaCouple le couple alpha qui dirige la meute
     */
    public Pack(String packName, AlphaCouple alphaCouple) {
        this.packName = packName;
        this.alphaCouple = alphaCouple;
        addAlphaCouplePack(alphaCouple);
    }

    /**
     * Crée une meute avec son couple alpha et d'autres membres.
     *
     * @param packName le nom de la meute
     * @param alphaCouple le couple alpha qui dirige la meute
     * @param werewolfSet les autres membres
     */
    public Pack(String packName, AlphaCouple alphaCouple, Set<Werewolf> werewolfSet) {
        this(packName, alphaCouple);
        for(Werewolf w : werewolfSet) addWerewolf(w);
    }

    /**
     * Donne la colonie de la meute.
     *
     * @return la colonie, ou null
     */
    public Colony getColony() {
        return colony;
    }

    /**
     * Enregistre la colonie de la meute. Seule la colonie l'appelle, quand elle ajoute ou retire la meute.
     *
     * @param colony la nouvelle colonie, ou null
     */
    void assignColonyInternal(Colony colony) {
        this.colony = colony;
    }

    /**
     * Donne le lieu où vit la meute.
     *
     * @return le lieu, ou null
     */
    public Place getPlace() {
        return place;
    }

    /**
     * Installe la meute dans un lieu.
     *
     * @param place le lieu
     * @throws IllegalArgumentException si le lieu est null ou ne peut pas accueillir la meute
     */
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

    /**
     * Fait quitter son lieu à la meute.
     *
     * @throws IllegalStateException si la meute n'est dans aucun lieu
     */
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

    /**
     * Déplace la meute dans un autre lieu. Se déplacer dans son propre lieu ne change rien.
     *
     * @param destination le nouveau lieu
     * @throws IllegalArgumentException si la destination est null, a déjà une meute,
     *         ou se trouve dans une zone d'une autre colonie
     */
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

    /**
     * Indique si c'est la saison des amours pour la meute.
     *
     * @return vrai pendant la saison des amours
     */
    public boolean isMatingSeason() {
        return matingSeason;
    }

    /**
     * Ouvre ou ferme la saison des amours pour la meute et tous ses membres.
     *
     * @param matingSeason vrai pour l'ouvrir, faux pour la fermer
     */
    public void setMatingSeason(boolean matingSeason) {
        this.matingSeason = matingSeason;
        for (Werewolf w : werewolfSet) {
            w.setInMatingSeason(matingSeason);
        }
    }

    /**
     * Ouvre la saison des amours pour la meute.
     *
     * @return l'événement qui ouvre la saison
     */
    public MatingSeason startMatingSeason() {
        MatingSeason event = MatingSeason.start();
        setMatingSeason(true);
        return event;
    }

    /**
     * Ferme la saison des amours pour la meute.
     *
     * @return l'événement qui ferme la saison
     */
    public MatingSeason endMatingSeason() {
        MatingSeason event = MatingSeason.end();
        setMatingSeason(false);
        return event;
    }

    /**
     * Indique si un loup-garou est le seul de son sexe à avoir son rang dans la meute.
     * Un tel loup-garou ne peut pas être rétrogradé.
     *
     * @param werewolf le loup-garou à vérifier
     * @return vrai si aucun autre membre du même sexe n'a le même rang
     */
    public boolean isLastWerewolfRankANDsex(Werewolf werewolf) {
        boolean isLastRank = true;

        for (Werewolf w :werewolfSet) {
            if(w != werewolf && werewolf.getSex() == w.getSex() && werewolf.getDominationRank() == w.getDominationRank())
                return false;
        }
        return isLastRank;
    }

    /**
     * Donne le couple alpha de la meute.
     *
     * @return le couple alpha
     */
    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    /**
     * Ajoute un loup-garou à la meute. Il quitte son ancienne meute, puis reçoit un rang :
     * OMEGA si la meute n'a pas encore d'oméga, sinon un rang au hasard en dessous de ALPHA.
     * Ajouter deux fois le même membre ne change rien.
     *
     * @param werewolf le loup-garou à ajouter
     * @throws IllegalArgumentException si le lieu de la meute est plein
     */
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

    /**
     * Donne l'impétuosité moyenne des membres.
     *
     * @return l'impétuosité moyenne
     * @throws RuntimeException si la meute n'a aucun membre
     */
    public float averageImpetuousness() {
        return averageImpetuousness(null);
    }

    /**
     * Donne l'impétuosité moyenne des membres, sans compter l'un d'eux.
     *
     * @param excludedWerewolf le membre à ne pas compter, ou null
     * @return l'impétuosité moyenne
     * @throws RuntimeException s'il n'y a aucun autre membre à compter
     */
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

    /**
     * Ajoute à la meute la femelle puis le mâle du couple alpha.
     *
     * @param alphaCouple le couple alpha
     */
    private void addAlphaCouplePack(AlphaCouple alphaCouple) {
        addWerewolf(alphaCouple.getFemaleAlpha());
        addWerewolf(alphaCouple.getMaleAlpha());
    }

    /**
     * Retire un loup-garou de la meute : il perd son rang et devient solitaire.
     * Un nouvel oméga est choisi si besoin.
     *
     * @param werewolf le loup-garou à retirer
     */
    public void deleteWerewolf(Werewolf werewolf) {
        if (werewolf.getDominationRank() == HierarchyRank.OMEGA) {
            --nbWerewolfOmega;
        }
        werewolfSet.remove(werewolf);
        werewolf.setPack(null);
        werewolf.setDominationRank(null);
        checkNbOmega();
    }

    /**
     * Fait d'un loup-garou un oméga. Son impétuosité devient plus basse que la moyenne des autres.
     *
     * @param werewolf le loup-garou qui devient oméga
     */
    public void passOmega(Werewolf werewolf) {
        ++nbWerewolfOmega;
        werewolf.setDominationRank(HierarchyRank.OMEGA);
        werewolf.setFactorImpetuousness(randomValueHierarchy.nextFloat()*averageImpetuousness(werewolf));
    }

    /**
     * Si la meute a plus de deux membres et aucun oméga, le membre de rang le plus bas devient oméga.
     */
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

    /**
     * Donne le nom de la meute.
     *
     * @return le nom
     */
    public String getPackName() {

        return packName;
    }

    /**
     * Affiche dans la console les caractéristiques de chaque membre.
     */
    public void showFeaturesWerewolves() {
       for(Werewolf w : werewolfSet) {
           System.out.println(w.toString());
       }
    }

    /**
     * Donne les membres de la meute.
     *
     * @return les membres
     */
    public Set<Werewolf> getWerewolfSet() {
        return werewolfSet;
    }

    /**
     * Remplace les membres de la meute.
     *
     * @param werewolfSet les nouveaux membres
     */
    public void setWerewolfSet(Set<Werewolf> werewolfSet) {
        this.werewolfSet = werewolfSet;
    }

    /**
     * Choisit la nouvelle femelle alpha : la femelle la plus impétueuse de la meute.
     *
     * @return la nouvelle femelle alpha
     * @throws IllegalArgumentException s'il ne reste aucune femelle
     */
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

    /**
     * Indique si la meute a encore un membre de rang BETA.
     *
     * @return vrai s'il y a un bêta
     */
    public boolean checkBetaRemaining() {
        for(Werewolf w : werewolfSet) {
            if(w.getDominationRank() == HierarchyRank.BETA) return true;
        }
        return false;
    }

    /**
     * Donne les membres et le nom de la meute.
     *
     * @return la meute sous forme de texte
     */
    @Override
    public String toString() {
        return "Pack{" +
                "werewolfSet=" + werewolfSet +
                ", packName='" + packName + '\'' +
                '}';
    }

    /**
     * Rétrograde, encore et encore, chaque membre dont le facteur de domination est sous le seuil,
     * jusqu'à ce que plus personne ne puisse être rétrogradé.
     */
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

    /**
     * Ajoute un loup-garou nouveau-né à la meute.
     *
     * @param werewolf le bébé, qui doit avoir 0 an
     * @throws IllegalArgumentException si le loup-garou n'est pas un bébé ou si le lieu est plein
     */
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

    /**
     * Forme un nouveau couple alpha après qu'un nouveau mâle a dominé l'ancien mâle alpha.
     * La femelle la plus impétueuse devient la femelle alpha ; si elle remplace l'ancienne,
     * l'ancienne femelle prend le rang de l'ancien mâle.
     *
     * @param newMaleAlpha le nouveau mâle alpha
     * @param oldMaleAlpha l'ancien mâle alpha
     */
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

    /**
     * Le couple alpha d'une meute : un mâle de rang ALPHA et une femelle.
     * Seul ce couple peut se reproduire, pendant la saison des amours.
     */
    public static class AlphaCouple {

        /**
         * Mâle alpha.
         */
        private Werewolf maleAlpha;

        /**
         * Femelle alpha.
         */
        private Werewolf femaleAlpha;

        /**
         * Crée un couple alpha.
         *
         * @param maleAlpha le mâle alpha, qui doit être un mâle de rang ALPHA
         * @param femaleAlpha la femelle alpha, qui doit être une femelle
         * @throws IllegalArgumentException si le couple ne respecte pas ces règles
         */
        public AlphaCouple(Werewolf maleAlpha, Werewolf femaleAlpha) {
            if (maleAlpha.getDominationRank() != HierarchyRank.ALPHA || (maleAlpha.getSex() != Sex.MALE || femaleAlpha.getSex() != Sex.FEMALE))
                throw new IllegalArgumentException("The alpha couple cannot be formed");
            this.maleAlpha = maleAlpha;
            this.femaleAlpha = femaleAlpha;
        }


        /**
         * Donne le mâle alpha.
         *
         * @return le mâle alpha
         */
        public Werewolf getMaleAlpha() {
            return maleAlpha;
        }

        /**
         * Donne la femelle alpha.
         *
         * @return la femelle alpha
         */
        public Werewolf getFemaleAlpha() {
            return femaleAlpha;
        }

        /**
         * Le couple a entre 1 et 7 bébés, qui rejoignent la meute.
         * Ils sont BETA si la meute n'a pas de bêta, GAMMA sinon.
         *
         * @throws IllegalArgumentException si le couple n'a pas de meute
         * @throws IllegalStateException si ce n'est pas la saison des amours
         */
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

        /**
         * Donne le mâle alpha et la femelle alpha.
         *
         * @return le couple sous forme de texte
         */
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
