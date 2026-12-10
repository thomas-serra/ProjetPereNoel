package src.events;

import src.characters.Character;

/**
 * Quelque chose qui va se passer dans un bâtiment.
 * Les bâtiments annoncent les événements aux personnages qui y sont abonnés.
 */
public abstract class Event {

    /**
     * Nom de l'événement.
     */
    private final String name;

    /**
     * Crée un événement.
     *
     * @param name le nom de l'événement
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    protected Event(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Donne le nom de l'événement.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Décrit l'événement.
     *
     * @return une phrase qui explique ce qui va se passer
     */
    public abstract String getDescription();

    /**
     * Effet déclenché quand un personnage abonné perçoit l'événement.
     * Les sous-classes peuvent la redéfinir pour modifier l'état du personnage.
     *
     * @param character le personnage qui perçoit l'événement
     */
    public void onPerceivedBy(Character character) {
        // Aucun effet par défaut
    }

    /**
     * Donne le nom et la description de l'événement.
     *
     * @return l'événement sous forme de texte
     */
    @Override
    public String toString() {
        return name + ": " + getDescription();
    }
}
