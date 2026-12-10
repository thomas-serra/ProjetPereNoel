package src.buildings;

import src.Observable;
import src.characters.Character;
import src.characters.creatures.Werewolf;
import src.events.Event;
import src.village.Place;

import java.util.ArrayList;
import java.util.List;

public class Building extends Observable<Event> {
    private String name;
    private float surface;
    private int capacity;
    private double cleanlinessDegree = 100.0;
    private Cleanliness cleanlinessStatus = Cleanliness.GOOD;
    private double durability = MAXIMUM_DURABILITY_LEVEL;
    private int nbCharacters = 0;
    private List<Character> lstCharacters = new ArrayList<>();
    private static final float MAXIMUM_CLEANLINESS_LEVEL = 100;
    private static final double MAXIMUM_DURABILITY_LEVEL = 100.0;
    private boolean closed = false;
    private Place place;

    public Building(float surface, int capacity) {
        this.name = getClass().getSimpleName();
        this.surface = surface;
        this.capacity = capacity;
    }

    public Building(String name, float surface, int capacity) {
        this(surface, capacity);
        setName(name);
    }

    public Building(String name, float surface, int capacity, double cleanlinessDegree, double durability) {
        this(name, surface, capacity);
        setCleanlinessDegree(cleanlinessDegree);
        setDurability(durability);
    }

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

    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        notifyObservers(event);
    }

    public void open() {
        closed = false;
    }

    public void close() {
        closed = true;
    }

    public boolean isClosed() {
        return closed;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Building name cannot be null or blank");
        }
        this.name = name;
    }

    public float getSurface() {
        return surface;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getCleanlinessDegree() {
        return cleanlinessDegree;
    }

    public void setCleanlinessDegree(double cleanlinessDegree) {
        if (Double.isNaN(cleanlinessDegree) || cleanlinessDegree < 0 || cleanlinessDegree > MAXIMUM_CLEANLINESS_LEVEL) {
            throw new IllegalArgumentException("Cleanliness degree must be between 0 and " + MAXIMUM_CLEANLINESS_LEVEL);
        }
        this.cleanlinessDegree = cleanlinessDegree;
        updateCleanlinessDegree();
    }

    public Cleanliness getCleanlinessStatus() {
        return cleanlinessStatus;
    }

    public double getDurability() {
        return durability;
    }

    public void setDurability(double durability) {
        if (Double.isNaN(durability) || durability < 0 || durability > MAXIMUM_DURABILITY_LEVEL) {
            throw new IllegalArgumentException("Durability must be between 0 and " + MAXIMUM_DURABILITY_LEVEL);
        }
        this.durability = durability;
    }

    public int getNbCharacters() {
        return nbCharacters;
    }

    public void updateNbCharacters() {
        this.nbCharacters = lstCharacters.size();
    }

    public void updateCleanlinessDegree() {
        if (cleanlinessDegree <= 33) {
            cleanlinessStatus = Cleanliness.BAD;
        } else if (cleanlinessDegree <= 66) {
            cleanlinessStatus = Cleanliness.CORRECT;
        } else {
            cleanlinessStatus = Cleanliness.GOOD;
        }
    }

    protected int getDegradationRate() {
        return 1;
    }

    protected void degradeCleanliness() {
        cleanlinessDegree -= getDegradationRate();

        if (cleanlinessDegree < 0) {
            cleanlinessDegree = 0;
        }

        updateCleanlinessDegree();
    }

    public void maintainBuilding() {
        if (cleanlinessStatus == Cleanliness.GOOD)
            throw new IllegalArgumentException("The building is already clean, it cannot be maintained");

        if (cleanlinessDegree + 30 > MAXIMUM_CLEANLINESS_LEVEL) {
            cleanlinessDegree = MAXIMUM_CLEANLINESS_LEVEL;
        } else {
            this.cleanlinessDegree = this.cleanlinessDegree + 30;
        }
        updateCleanlinessDegree();
    }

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

    public String getCharacteristics() {
        return name
                + " | surface=" + surface
                + " | capacity=" + nbCharacters + "/" + capacity
                + " | cleanliness=" + cleanlinessDegree + " (" + cleanlinessStatus + ")"
                + " | durability=" + durability
                + " | closed=" + closed;
    }

    public StringBuilder getCharacteristicsCharacters() {
        StringBuilder str = new StringBuilder();
        for (Character c : lstCharacters) str.append(c.toString()).append('\n');
        return str;
    }

    public String getCharacteristicsCharacter(Character character) {
        if (lstCharacters.contains(character)) {
            return character.toString();
        } else {
            return "This character is not in this building";
        }
    }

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

    public List<Character> getLstCharacters() {
        return this.lstCharacters;
    }

    public Place getPlace() {
        return place;
    }

    public void setPlace(Place place) {
        this.place = place;
    }

    public enum Cleanliness {
        BAD, CORRECT, GOOD
    }
}
