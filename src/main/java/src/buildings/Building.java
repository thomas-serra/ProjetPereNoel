package src.buildings;

import src.characters.Character;
import java.util.List;

public class Building {
    private float surface;
    private int capacity;
    private double cleanlinessDegree = 100.0;
    private Cleanliness cleanlinessStatus = Cleanliness.GOOD;
    private int nbCharacters = 0;
    private List<Character> lstCharacters;
    private static final float MAXIMUM_CLEANLINESS_LEVEL = 100;
    private boolean closed = true;

    public Building(float surface,int capacity) {
        this.surface = surface;
        this.capacity = capacity;
    }

    public void welcomeCharacter(Character c) {
        if(nbCharacters < capacity & !closed) {
            lstCharacters.add(c);
            updateNbCharacters();
        }
        else throw new IllegalArgumentException("La capacite du batiment est deja atteint");
    }
    public void open() {
        closed = true;
    }

    public void close() {
        closed = false;
    }

    public void updateNbCharacters() {
        this.nbCharacters = lstCharacters.size();
    }
    public void updateCleanlinessDegree() {
        if (cleanlinessDegree <= 33) {
            cleanlinessStatus = Cleanliness.BAD;
        } 
        else if (cleanlinessDegree <= 66) {
            cleanlinessStatus = Cleanliness.CORRECT; 
        }
        else cleanlinessStatus = Cleanliness.GOOD;
    }

    public void entertainingBuilding() {
        if (cleanlinessStatus == Cleanliness.GOOD)
            throw new IllegalArgumentException("Le batiment est deja propre impossible de le maintenir");

        if(cleanlinessDegree + 30 > MAXIMUM_CLEANLINESS_LEVEL) {
            cleanlinessDegree = MAXIMUM_CLEANLINESS_LEVEL;
        }
        else this.cleanlinessDegree = this.cleanlinessDegree + 30;
    }

    public StringBuilder getCharacteristicsCharacters() {
        StringBuilder str = new StringBuilder();
        for(Character c : lstCharacters) str.append(c.toString()+'\n');
        return str;
    }

    public String getCharacteristicsCharacter(Character character) {

        if(lstCharacters.contains(character)) {
            return character.toString();
        }
        else return "Ce personnage ne se trouve pas dans cette maison";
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

    private static enum Cleanliness {
        BAD,CORRECT,GOOD
    }
}
