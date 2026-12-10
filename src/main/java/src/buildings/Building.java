package src.buildings;

import src.Observable;
import src.characters.Character;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.VisitingChild;
import src.events.Event;
import src.village.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * Bâtiment du village. Il peut contenir plusieurs personnages, dans la limite de sa capacité d'accueil.
 * Il a une superficie, un degré de propreté (mauvais, correct ou bon) et une durabilité.
 * Il peut être entretenu quand il est sale, et réparé quand sa durabilité n'est pas au maximum.
 * Les personnages présents sont abonnés au bâtiment et reçoivent les événements qu'il annonce.
 */
public class Building extends Observable<Event> {

    /**
     * Nom du bâtiment.
     */
    private String name;

    /**
     * Superficie du bâtiment.
     */
    private float surface;

    /**
     * Nombre maximal de personnages.
     */
    private int capacity;

    /**
     * Degré de propreté, de 0 (très sale) à 100 (très propre).
     */
    private double cleanlinessDegree = 100.0;

    /**
     * État de propreté déduit du degré de propreté.
     */
    private Cleanliness cleanlinessStatus = Cleanliness.GOOD;

    /**
     * Durabilité, de 0 (en ruine) à 100 (comme neuf).
     */
    private double durability = MAXIMUM_DURABILITY_LEVEL;

    /**
     * Nombre de personnages présents.
     */
    private int nbCharacters = 0;

    /**
     * Personnages présents.
     */
    private List<Character> lstCharacters = new ArrayList<>();

    /**
     * Degré de propreté maximal.
     */
    private static final float MAXIMUM_CLEANLINESS_LEVEL = 100;

    /**
     * Durabilité maximale.
     */
    private static final double MAXIMUM_DURABILITY_LEVEL = 100.0;

    /**
     * Vrai si le bâtiment est fermé et refuse les nouveaux arrivants.
     */
    private boolean closed = false;

    /**
     * Lieu où se trouve le bâtiment, ou null.
     */
    private Place place;

    /**
     * Crée un bâtiment qui porte le nom de sa classe, propre et en parfait état.
     *
     * @param surface la superficie du bâtiment
     * @param capacity le nombre maximal de personnages
     */
    public Building(float surface, int capacity) {
        this.name = getClass().getSimpleName();
        this.surface = surface;
        this.capacity = capacity;
    }

    /**
     * Crée un bâtiment nommé, propre et en parfait état.
     *
     * @param name le nom du bâtiment
     * @param surface la superficie du bâtiment
     * @param capacity le nombre maximal de personnages
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Building(String name, float surface, int capacity) {
        this(surface, capacity);
        setName(name);
    }

    /**
     * Crée un bâtiment nommé, avec une propreté et une durabilité données.
     *
     * @param name le nom du bâtiment
     * @param surface la superficie du bâtiment
     * @param capacity le nombre maximal de personnages
     * @param cleanlinessDegree le degré de propreté, de 0 à 100
     * @param durability la durabilité, de 0 à 100
     * @throws IllegalArgumentException si le nom est vide ou si une valeur n'est pas entre 0 et 100
     */
    public Building(String name, float surface, int capacity, double cleanlinessDegree, double durability) {
        this(name, surface, capacity);
        setCleanlinessDegree(cleanlinessDegree);
        setDurability(durability);
    }

    /**
     * Accueille un personnage. Il quitte son ancien bâtiment et s'abonne à celui-ci.
     * Un loup-garou solitaire est aussi ajouté aux solitaires du lieu.
     * Accueillir un personnage déjà présent ne change rien.
     *
     * @param c le personnage à accueillir
     * @throws IllegalArgumentException si le personnage est null, si le bâtiment est fermé ou plein,
     *         ou si le lieu est plein
     */
    public void welcomeCharacter(Character c) {
        if (c == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        if (closed) {
            throw new IllegalArgumentException("The building is closed");
        }
        if (lstCharacters.contains(c)) {
            return;
        }
        if (nbCharacters >= capacity) {
            throw new IllegalArgumentException("The building's capacity has already been reached");
        }
        if (place != null) {
            place.validateCharacterCapacity(c);
        }
        if (c.getCurrentBuilding() != null && c.getCurrentBuilding() != this) {
            c.getCurrentBuilding().removeCharacter(c);
        }
        lstCharacters.add(c);
        updateNbCharacters();
        subscribe(c);
        c.setCurrentBuilding(this);
        if (this.place != null && c instanceof Werewolf werewolf && werewolf.isSolitary()) {
            this.place.addSolitaryWerewolf(werewolf);
        }
    }

    /**
     * Retire un personnage du bâtiment, qui ne reçoit plus ses événements.
     *
     * @param c le personnage à retirer
     * @throws IllegalArgumentException si le personnage n'est pas dans le bâtiment
     */
    public void removeCharacter(Character c) {
        if (c == null || !lstCharacters.contains(c)) {
            throw new IllegalArgumentException("This character is not in this building");
        }
        lstCharacters.remove(c);
        updateNbCharacters();
        unsubscribe(c);
        if (c.getCurrentBuilding() == this) {
            c.setCurrentBuilding(null);
        }
    }

    /**
     * Annonce un événement à tous les personnages présents.
     *
     * @param event l'événement à annoncer
     * @throws IllegalArgumentException si l'événement est null
     */
    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        notifyObservers(event);
    }

    /**
     * Ouvre le bâtiment : il accueille de nouveau des personnages.
     */
    public void open() {
        closed = false;
    }

    /**
     * Ferme le bâtiment : il refuse les nouveaux arrivants.
     */
    public void close() {
        closed = true;
    }

    /**
     * Indique si le bâtiment est fermé.
     *
     * @return vrai s'il est fermé
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Donne le nom du bâtiment.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Change le nom du bâtiment.
     *
     * @param name le nouveau nom
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Building name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Donne la superficie du bâtiment.
     *
     * @return la superficie
     */
    public float getSurface() {
        return surface;
    }

    /**
     * Donne le nombre maximal de personnages.
     *
     * @return la capacité d'accueil
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Donne le degré de propreté.
     *
     * @return le degré de propreté, de 0 à 100
     */
    public double getCleanlinessDegree() {
        return cleanlinessDegree;
    }

    /**
     * Change le degré de propreté, et l'état de propreté avec lui.
     *
     * @param cleanlinessDegree le nouveau degré de propreté, de 0 à 100
     * @throws IllegalArgumentException si la valeur n'est pas entre 0 et 100
     */
    public void setCleanlinessDegree(double cleanlinessDegree) {
        if (Double.isNaN(cleanlinessDegree) || cleanlinessDegree < 0 || cleanlinessDegree > MAXIMUM_CLEANLINESS_LEVEL) {
            throw new IllegalArgumentException("Cleanliness degree must be between 0 and " + MAXIMUM_CLEANLINESS_LEVEL);
        }
        this.cleanlinessDegree = cleanlinessDegree;
        updateCleanlinessDegree();
    }

    /**
     * Donne l'état de propreté : mauvais, correct ou bon.
     *
     * @return l'état de propreté
     */
    public Cleanliness getCleanlinessStatus() {
        return cleanlinessStatus;
    }

    /**
     * Donne la durabilité du bâtiment.
     *
     * @return la durabilité, de 0 à 100
     */
    public double getDurability() {
        return durability;
    }

    /**
     * Change la durabilité du bâtiment.
     *
     * @param durability la nouvelle durabilité, de 0 à 100
     * @throws IllegalArgumentException si la valeur n'est pas entre 0 et 100
     */
    public void setDurability(double durability) {
        if (Double.isNaN(durability) || durability < 0 || durability > MAXIMUM_DURABILITY_LEVEL) {
            throw new IllegalArgumentException("Durability must be between 0 and " + MAXIMUM_DURABILITY_LEVEL);
        }
        this.durability = durability;
    }

    /**
     * Donne le nombre de personnages présents.
     *
     * @return le nombre de personnages
     */
    public int getNbCharacters() {
        return nbCharacters;
    }

    /**
     * Met à jour le nombre de personnages à partir de la liste des personnages présents.
     */
    public void updateNbCharacters() {
        this.nbCharacters = lstCharacters.size();
    }

    /**
     * Met à jour l'état de propreté à partir du degré de propreté :
     * mauvais jusqu'à 33, correct jusqu'à 66, bon au-dessus.
     */
    public void updateCleanlinessDegree() {
        if (cleanlinessDegree <= 33) {
            cleanlinessStatus = Cleanliness.BAD;
        } else if (cleanlinessDegree <= 66) {
            cleanlinessStatus = Cleanliness.CORRECT;
        } else {
            cleanlinessStatus = Cleanliness.GOOD;
        }
    }

    /**
     * Donne de combien la propreté baisse à chaque dégradation. Les sous-classes peuvent la changer.
     *
     * @return la baisse de propreté, 1 par défaut
     */
    protected int getDegradationRate() {
        return 1;
    }

    /**
     * Fait baisser la propreté du bâtiment de sa vitesse de dégradation, sans descendre sous 0.
     */
    protected void degradeCleanliness() {
        cleanlinessDegree -= getDegradationRate();

        if (cleanlinessDegree < 0) {
            cleanlinessDegree = 0;
        }

        updateCleanlinessDegree();
    }

    /**
     * Fait faire aux personnages présents les activités du bâtiment ; la boucle du temps l'appelle à chaque unité de temps.
     * Dans tous les bâtiments, les enfants visiteurs se divertissent, car ils se divertissent partout où ils vont.
     * Les sous-classes ajoutent les activités qui leur sont propres.
     */
    public void performActivities() {
        for (Character character : new ArrayList<>(getLstCharacters())) {
            if (character instanceof VisitingChild child) {
                child.toHaveFun();
            }
        }
    }

    /**
     * Entretient le bâtiment, s'il est sale et vide : son degré de propreté monte de 30, sans dépasser 100.
     *
     * @throws IllegalArgumentException si le bâtiment est déjà propre ou s'il n'est pas vide
     */
    public void maintainBuilding() {
        if (cleanlinessStatus == Cleanliness.GOOD)
            throw new IllegalArgumentException("The building is already clean, it cannot be maintained");
        if (!getLstCharacters().isEmpty())
            throw new IllegalArgumentException("The building must be empty to be maintained");

        if (cleanlinessDegree + 30 > MAXIMUM_CLEANLINESS_LEVEL) {
            cleanlinessDegree = MAXIMUM_CLEANLINESS_LEVEL;
        } else {
            this.cleanlinessDegree = this.cleanlinessDegree + 30;
        }
        updateCleanlinessDegree();
    }

    /**
     * Répare le bâtiment : sa durabilité monte de 30, sans dépasser 100.
     *
     * @throws IllegalArgumentException si la durabilité est déjà au maximum
     */
    public void repairBuilding() {
        if (durability >= MAXIMUM_DURABILITY_LEVEL) {
            throw new IllegalArgumentException("The building is already at maximum durability, it cannot be repaired");
        }
        if (durability + 30 > MAXIMUM_DURABILITY_LEVEL) {
            durability = MAXIMUM_DURABILITY_LEVEL;
        } else {
            durability += 30;
        }
    }

    /**
     * Décrit le bâtiment sur une ligne : nom, superficie, occupation, propreté, durabilité et fermeture.
     *
     * @return les caractéristiques du bâtiment
     */
    public String getCharacteristics() {
        return name
                + " | surface=" + surface
                + " | capacity=" + nbCharacters + "/" + capacity
                + " | cleanliness=" + cleanlinessDegree + " (" + cleanlinessStatus + ")"
                + " | durability=" + durability
                + " | closed=" + closed;
    }

    /**
     * Décrit chaque personnage présent, un par ligne.
     *
     * @return les caractéristiques des personnages
     */
    public StringBuilder getCharacteristicsCharacters() {
        StringBuilder str = new StringBuilder();
        for (Character c : lstCharacters) str.append(c.toString()).append('\n');
        return str;
    }

    /**
     * Décrit un personnage, s'il est présent.
     *
     * @param character le personnage à décrire
     * @return ses caractéristiques, ou un message s'il n'est pas dans ce bâtiment
     */
    public String getCharacteristicsCharacter(Character character) {
        if (lstCharacters.contains(character)) {
            return character.toString();
        } else {
            return "This character is not in this building";
        }
    }

    /**
     * Donne tous les attributs du bâtiment sous forme de texte.
     *
     * @return le bâtiment sous forme de texte
     */
    @Override
    public String toString() {
        return "Building{" +
                "name='" + name + '\'' +
                ", surface=" + surface +
                ", capacity=" + capacity +
                ", cleanlinessDegree=" + cleanlinessDegree +
                ", cleanlinessStatus=" + cleanlinessStatus +
                ", durability=" + durability +
                ", nbCharacters=" + nbCharacters +
                '}';
    }

    /**
     * Donne la liste des personnages présents.
     *
     * @return les personnages présents
     */
    public List<Character> getLstCharacters() {
        return this.lstCharacters;
    }

    /**
     * Donne le lieu où se trouve le bâtiment.
     *
     * @return le lieu, ou null
     */
    public Place getPlace() {
        return place;
    }

    /**
     * Change le lieu où se trouve le bâtiment.
     *
     * @param place le nouveau lieu
     */
    public void setPlace(Place place) {
        this.place = place;
    }

    /**
     * Les états de propreté d'un bâtiment : BAD (mauvais) jusqu'à 33, CORRECT jusqu'à 66, GOOD (bon) au-dessus.
     */
    public enum Cleanliness {
        BAD, CORRECT, GOOD
    }
}
