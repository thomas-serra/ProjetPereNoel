package src.village;

import src.buildings.Building;
import src.buildings.ClockTower;
import src.buildings.HouseOfSantaClaus;
import src.characters.Character;
import src.characters.Character.Sex;
import src.characters.creatures.Werewolf;
import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.HierarchyRank;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Lieu d'une zone ({@link Zone}), identifié par un nom. Il peut contenir un nombre limité de bâtiments ({@link Building}),
 * au plus une meute de loups-garous ({@link Pack}), et des loups-garous solitaires ({@link Werewolf}) qui y errent.
 * Sa superficie et son nombre de personnages sont limités.
 */
public class Place {

    /**
     * Superficie maximale des bâtiments d'un lieu, en m².
     */
    public static final float MAXIMUM_SURFACE = 1000.0f;

    /**
     * Nombre maximal de personnages dans un lieu.
     */
    public static final int MAXIMUM_CHARACTERS = 50;

    /**
     * Nom du lieu.
     */
    private String name;

    /**
     * Nombre maximal de bâtiments.
     */
    private final int buildingCapacity;

    /**
     * Bâtiments du lieu.
     */
    private final List<Building> buildings = new ArrayList<>();

    /**
     * Loups-garous solitaires qui errent dans le lieu.
     */
    private final List<Werewolf> solitaryWerewolves = new ArrayList<>();

    /**
     * Zone du lieu, ou null.
     */
    private Zone zone;

    /**
     * Meute qui vit dans le lieu, ou null.
     */
    private Pack pack;

    /**
     * Crée un lieu vide.
     *
     * @param name le nom du lieu
     * @param buildingCapacity le nombre maximal de bâtiments
     * @throws IllegalArgumentException si le nom est vide ou la capacité négative
     */
    public Place(String name, int buildingCapacity) {
        setName(name);
        if (buildingCapacity < 0) {
            throw new IllegalArgumentException("Building capacity cannot be negative");
        }
        this.buildingCapacity = buildingCapacity;
    }

    /**
     * Donne le nom du lieu.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Change le nom du lieu.
     *
     * @param name le nouveau nom
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Place name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Donne le nombre maximal de bâtiments.
     *
     * @return la capacité en bâtiments
     */
    public int getBuildingCapacity() {
        return buildingCapacity;
    }

    /**
     * Donne le nombre de bâtiments du lieu.
     *
     * @return le nombre de bâtiments
     */
    public int getNbBuildings() {
        return buildings.size();
    }

    /**
     * Indique si le lieu a atteint son nombre maximal de bâtiments.
     *
     * @return vrai s'il est plein
     */
    public boolean isFull() {
        return buildings.size() >= buildingCapacity;
    }

    /**
     * Donne les bâtiments du lieu. La liste ne peut pas être modifiée.
     *
     * @return les bâtiments
     */
    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    /**
     * Indique si un bâtiment se trouve dans le lieu.
     *
     * @param building le bâtiment cherché
     * @return vrai s'il est dans le lieu
     */
    public boolean containsBuilding(Building building) {
        return buildings.contains(building);
    }

    /**
     * Indique si un bâtiment est unique dans le village : la maison du Père Noël et la tour de l'horloge.
     *
     * @param building le bâtiment à vérifier
     * @return vrai si le village ne peut en avoir qu'un
     */
    public static boolean isUniqueBuilding(Building building) {
        return building instanceof HouseOfSantaClaus || building instanceof ClockTower;
    }

    /**
     * Indique si ce lieu contient déjà un bâtiment d'une sorte donnée.
     *
     * @param kind la sorte de bâtiment cherchée
     * @return vrai si le lieu en contient un
     */
    public boolean hasBuildingOfKind(Class<? extends Building> kind) {
        return buildings.stream().anyMatch(kind::isInstance);
    }

    /**
     * Indique si le village (ce lieu et les autres lieux de sa zone) contient déjà un bâtiment d'une sorte donnée.
     *
     * @param kind la sorte de bâtiment cherchée
     * @return vrai si le village en contient un
     */
    private boolean villageHasBuildingOfKind(Class<? extends Building> kind) {
        if (hasBuildingOfKind(kind)) {
            return true;
        }
        return zone != null && zone.getPlaces().stream().anyMatch(place -> place.hasBuildingOfKind(kind));
    }

    /**
     * Ajoute un bâtiment au lieu, si le lieu a encore de la place en bâtiments, en superficie et en personnages.
     *
     * @param building le bâtiment à ajouter
     * @throws IllegalArgumentException si le bâtiment est null, est déjà dans un lieu, si une limite du lieu
     *         serait dépassée, ou si c'est un deuxième bâtiment unique (maison du Père Noël, tour de l'horloge)
     */
    public void addBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        if (buildings.contains(building)) {
            throw new IllegalArgumentException("This building is already in this place");
        }
        if (building.getPlace() != null) {
            throw new IllegalArgumentException("This building already belongs to another place");
        }
        if (isUniqueBuilding(building) && villageHasBuildingOfKind(building.getClass())) {
            throw new IllegalArgumentException("There can only be one " + building.getClass().getSimpleName() + " in the village");
        }
        if (buildings.size() >= buildingCapacity) {
            throw new IllegalArgumentException("The place's building capacity has already been reached");
        }
        float totalSurface = getTotalSurface() + building.getSurface();
        if (!Float.isFinite(building.getSurface()) || building.getSurface() < 0 || totalSurface > MAXIMUM_SURFACE) {
            throw new IllegalArgumentException("The place's maximum surface of " + MAXIMUM_SURFACE + " m² would be exceeded");
        }
        Set<Character> characters = new LinkedHashSet<>(getVillageCharacters());
        characters.addAll(building.getLstCharacters());
        if (characters.size() > MAXIMUM_CHARACTERS) {
            throw new IllegalArgumentException("The place's maximum capacity of " + MAXIMUM_CHARACTERS + " characters would be exceeded");
        }
        buildings.add(building);
        building.setPlace(this);
    }

    /**
     * Donne la superficie totale des bâtiments du lieu.
     *
     * @return la superficie totale, en m²
     */
    public float getTotalSurface() {
        float totalSurface = 0;
        for (Building building : buildings) {
            totalSurface += building.getSurface();
        }
        return totalSurface;
    }

    /**
     * Donne tous les personnages du lieu, sans doublon : ceux des bâtiments, ceux de la meute et les solitaires.
     *
     * @return les personnages, dans une liste qui ne peut pas être modifiée
     */
    public List<Character> getVillageCharacters() {
        Set<Character> characters = new LinkedHashSet<>();
        for (Building building : buildings) {
            characters.addAll(building.getLstCharacters());
        }
        if (pack != null) {
            characters.addAll(pack.getWerewolfSet());
        }
        characters.addAll(solitaryWerewolves);
        return Collections.unmodifiableList(new ArrayList<>(characters));
    }

    /**
     * Donne le nombre de personnages du lieu.
     *
     * @return le nombre de personnages
     */
    public int getNbCharacters() {
        return getVillageCharacters().size();
    }

    /**
     * Vérifie qu'un personnage peut encore entrer dans le lieu sans dépasser le nombre maximal de personnages.
     *
     * @param character le personnage qui veut entrer
     * @throws IllegalArgumentException si le personnage est null ou si le lieu est plein
     */
    public void validateCharacterCapacity(Character character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        if (!getVillageCharacters().contains(character) && getNbCharacters() >= MAXIMUM_CHARACTERS) {
            throw new IllegalArgumentException("The place's maximum capacity of " + MAXIMUM_CHARACTERS + " characters has been reached");
        }
    }

    /**
     * Vérifie qu'une meute peut s'installer sans dépasser le nombre maximal de personnages.
     *
     * @param incomingPack la meute qui arrive
     * @throws IllegalArgumentException si le lieu deviendrait trop plein
     */
    private void validatePackCapacity(Pack incomingPack) {
        Set<Character> characters = new LinkedHashSet<>(getVillageCharacters());
        characters.addAll(incomingPack.getWerewolfSet());
        if (characters.size() > MAXIMUM_CHARACTERS) {
            throw new IllegalArgumentException("The place's maximum capacity of " + MAXIMUM_CHARACTERS + " characters would be exceeded");
        }
    }

    /**
     * Indique si le Père Noël est présent, c'est-à-dire si sa maison se trouve dans le lieu.
     *
     * @return vrai si la maison du Père Noël est dans le lieu
     */
    public boolean isSantaClausPresent() {
        return buildings.stream().anyMatch(HouseOfSantaClaus.class::isInstance);
    }

    /**
     * Retire un bâtiment du lieu.
     *
     * @param building le bâtiment à retirer
     * @throws IllegalArgumentException si le bâtiment n'est pas dans le lieu
     */
    public void removeBuilding(Building building) {
        if (building == null || !buildings.contains(building)) {
            throw new IllegalArgumentException("This building is not in this place");
        }
        buildings.remove(building);
        if (building.getPlace() == this) {
            building.setPlace(null);
        }
    }

    /**
     * Donne la meute qui vit dans le lieu.
     *
     * @return la meute, ou null
     */
    public Pack getPack() {
        return pack;
    }

    /**
     * Indique si une meute vit dans le lieu.
     *
     * @return vrai s'il y a une meute
     */
    public boolean hasPack() {
        return pack != null;
    }

    /**
     * Installe une meute de loups-garous ({@link Pack}) dans ce lieu.
     * Un lieu contient au plus une meute, une meute ne peut être que dans un seul lieu à la fois,
     * et toutes les meutes d'une même {@link Zone} doivent appartenir à la même colonie ({@link Colony}).
     *
     * @param pack la meute à installer ici
     * @throws IllegalArgumentException si la meute est null, est déjà dans un lieu, si le lieu a déjà une meute,
     *         s'il deviendrait trop plein, ou si la meute est d'une autre colonie que celle de la zone
     */
    public void addPack(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("Pack cannot be null");
        }
        if (this.pack != null) {
            throw new IllegalArgumentException("There is already a pack in this place");
        }
        if (pack.getPlace() != null) {
            throw new IllegalArgumentException("This pack is already in another place");
        }
        validatePackCapacity(pack);
        Colony existingZoneColony = zone != null ? zone.getColony() : null;
        if (existingZoneColony != null && pack.getColony() != null && pack.getColony() != existingZoneColony) {
            throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
        }

        this.pack = pack;
        pack.setPlace(this);

        if (zone != null) {
            if (existingZoneColony != null && pack.getColony() == null) {
                existingZoneColony.addPack(pack);
            } else if (existingZoneColony == null && pack.getColony() != null) {
                for (Pack otherPack : zone.getPacks()) {
                    if (otherPack.getColony() == null) {
                        pack.getColony().addPack(otherPack);
                    }
                }
            }
        }
    }

    /**
     * Fait partir la meute du lieu.
     *
     * @throws IllegalStateException s'il n'y a pas de meute dans le lieu
     */
    public void removePack() {
        if (this.pack == null) {
            throw new IllegalStateException("There is no pack in this place");
        }
        Pack removed = this.pack;
        this.pack = null;
        if (removed.getPlace() == this) {
            removed.leavePlace();
        }
    }

    /**
     * Donne les loups-garous solitaires du lieu. La liste ne peut pas être modifiée.
     *
     * @return les loups-garous solitaires
     */
    public List<Werewolf> getSolitaryWerewolves() {
        return Collections.unmodifiableList(solitaryWerewolves);
    }

    /**
     * Accueille un loup-garou solitaire dans ce lieu.
     * S'il n'y a pas de meute ici et qu'un loup-garou solitaire de l'autre sexe est déjà là,
     * ils se rencontrent, forment une nouvelle {@link Pack} et ne sont plus solitaires.
     *
     * @param werewolf le loup-garou solitaire qui arrive dans ce lieu
     * @return la nouvelle {@link Pack} si une rencontre en a formé une, sinon {@code null}
     * @throws IllegalArgumentException si le loup-garou est null, n'est pas solitaire, ou si le lieu est plein
     */
    public Pack addSolitaryWerewolf(Werewolf werewolf) {
        if (werewolf == null) {
            throw new IllegalArgumentException("Werewolf cannot be null");
        }
        if (!werewolf.isSolitary()) {
            throw new IllegalArgumentException("Only a solitary werewolf can roam independently in a place");
        }
        validateCharacterCapacity(werewolf);
        if (werewolf.getCurrentPlace() != null && werewolf.getCurrentPlace() != this) {
            werewolf.getCurrentPlace().removeSolitaryWerewolf(werewolf);
        }
        if (!solitaryWerewolves.contains(werewolf)) {
            solitaryWerewolves.add(werewolf);
        }
        werewolf.assignCurrentPlace(this);

        if (!hasPack()
                && werewolf.isAlive()
                && werewolf.getTransformationState() != Werewolf.TransformationState.DEFINITIVE_HUMAN) {
            for (Werewolf candidate : new ArrayList<>(solitaryWerewolves)) {
                if (candidate != werewolf
                        && candidate.isSolitary()
                        && candidate.isAlive()
                        && candidate.getTransformationState() != Werewolf.TransformationState.DEFINITIVE_HUMAN
                        && candidate.getSex() != werewolf.getSex()) {
                    return formPackFromSolitaryPair(werewolf, candidate);
                }
            }
        }
        return null;
    }

    /**
     * Retire un loup-garou solitaire du lieu. Retirer null ne fait rien.
     *
     * @param werewolf le loup-garou solitaire à retirer
     */
    public void removeSolitaryWerewolf(Werewolf werewolf) {
        if (werewolf == null) {
            return;
        }
        solitaryWerewolves.remove(werewolf);
        if (werewolf.getCurrentPlace() == this) {
            werewolf.assignCurrentPlace(null);
        }
    }

    /**
     * Forme une nouvelle meute à partir d'un mâle et d'une femelle solitaires : ils deviennent le couple alpha.
     *
     * @param w1 le premier loup-garou solitaire
     * @param w2 le second loup-garou solitaire, de l'autre sexe
     * @return la nouvelle meute, installée dans ce lieu
     * @throws IllegalArgumentException si les deux loups-garous ne sont pas distincts ou sont du même sexe
     * @throws IllegalStateException si l'un d'eux n'est pas solitaire ou si le lieu a déjà une meute
     */
    public Pack formPackFromSolitaryPair(Werewolf w1, Werewolf w2) {
        if (w1 == null || w2 == null || w1 == w2) {
            throw new IllegalArgumentException("Two distinct solitary werewolves are required");
        }
        if (!w1.isSolitary() || !w2.isSolitary()) {
            throw new IllegalStateException("Both werewolves must be solitary to form a new pack");
        }
        if (w1.getSex() == w2.getSex()) {
            throw new IllegalArgumentException("A new pack can only be formed between a solitary male and a solitary female");
        }
        if (hasPack()) {
            throw new IllegalStateException("Cannot form a new pack in a place that already has a pack");
        }

        Werewolf male = w1.getSex() == Sex.MALE ? w1 : w2;
        Werewolf female = w1.getSex() == Sex.FEMALE ? w1 : w2;

        male.prepareToJoinPack();
        female.prepareToJoinPack();

        male.setDominationRank(HierarchyRank.ALPHA);
        female.setDominationRank(HierarchyRank.ALPHA);

        Pack newPack = new Pack("Pack of " + male.getName() + " and " + female.getName(),
                new Pack.AlphaCouple(male, female));
        addPack(newPack);
        return newPack;
    }

    /**
     * Annonce un événement à tous les bâtiments du lieu.
     *
     * @param event l'événement à annoncer
     * @throws IllegalArgumentException si l'événement est null
     */
    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        for (Building building : new ArrayList<>(buildings)) {
            building.announceEvent(event);
        }
    }

    /**
     * Donne la zone du lieu.
     *
     * @return la zone, ou null
     */
    public Zone getZone() {
        return zone;
    }

    /**
     * Change la zone du lieu. La zone l'appelle quand elle ajoute ou retire le lieu.
     *
     * @param zone la nouvelle zone, ou null
     */
    public void setZone(Zone zone) {
        this.zone = zone;
    }

    /**
     * Décrit le lieu : nom, bâtiments, superficie, personnages, meute, et si le Père Noël est arrivé.
     *
     * @return le lieu sous forme de texte
     */
    @Override
    public String toString() {
        StringBuilder display = new StringBuilder("Place{")
                .append("name='").append(name).append('\'')
                .append(", buildingCapacity=").append(buildingCapacity)
                .append(", nbBuildings=").append(buildings.size())
                .append(", superficie=").append(getTotalSurface()).append("/").append(MAXIMUM_SURFACE).append(" m²")
                .append(", personnages=").append(getNbCharacters()).append("/").append(MAXIMUM_CHARACTERS)
                .append(", pack=").append(pack == null ? "none" : pack.getPackName())
                .append(", bâtiments=[");
        for (int i = 0; i < buildings.size(); i++) {
            if (i > 0) {
                display.append(", ");
            }
            Building building = buildings.get(i);
            display.append(building.getClass().getSimpleName())
                    .append(" (personnages=").append(building.getLstCharacters()).append(')');
        }
        display.append(']');
        if (!isSantaClausPresent()) {
            display.append(", Le père noël n'est pas arrivé");
        }
        return display.append('}').toString();
    }
}
