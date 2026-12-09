package src.buildings;

import src.Observable;
import src.characters.Character;
import src.characters.creatures.Werewolf;
import src.events.Event;
import src.village.Place;

import java.util.ArrayList;
import java.util.List;

public class Building extends Observable<Event> {
    private float surface;
    private int capacity;
    private double cleanlinessDegree = 100.0;
    private Cleanliness cleanlinessStatus = Cleanliness.GOOD;
    private int nbCharacters = 0;
    private List<Character> lstCharacters = new ArrayList<>();
    private static final float MAXIMUM_CLEANLINESS_LEVEL = 100;
    private boolean closed = false;
    private Place place;

    public Building(float surface, int capacity) {
        this.surface = surface;
        this.capacity = capacity;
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
        if (c.getCurrentBuilding() != null && c.getCurrentBuilding() != this) {
            if (c instanceof Werewolf && c.getCurrentBuilding() instanceof Enclosure<?> enclosure && enclosure.isClosed()) {
                throw new IllegalStateException("A werewolf cannot leave a closed enclosure to enter another building");
            }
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
        if (event instanceof src.events.FuneralMeeting funeralMeeting) {
            funeralMeeting.prepareForAnnouncementIn(this);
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

    public int getCapacity() {
        return capacity;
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
                "surface=" + surface +
                ", capacity=" + capacity +
                ", cleanlinessDegree=" + cleanlinessDegree +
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

    private static enum Cleanliness {
        BAD, CORRECT, GOOD
    }
}
