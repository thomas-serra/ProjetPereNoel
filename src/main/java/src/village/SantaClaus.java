package src.village;

import src.buildings.Building;
import src.characters.Character;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Le Père Noël, qui dirige le village depuis un menu. Il n'existe qu'un seul Père Noël (singleton).
 * Il peut afficher les bâtiments triés, inspecter un bâtiment, demander son entretien ou sa réparation,
 * et transférer un personnage d'un bâtiment à un autre.
 */
public final class SantaClaus {

    /**
     * Le seul et unique Père Noël.
     */
    private static final SantaClaus INSTANCE = new SantaClaus();

    /**
     * Constructeur privé : il n'y a qu'un seul Père Noël.
     */
    private SantaClaus() {
    }

    /**
     * Donne le seul et unique Père Noël.
     *
     * @return le Père Noël
     */
    public static SantaClaus getInstance() {
        return INSTANCE;
    }

    /**
     * Inspecte un bâtiment et affiche dans la console ses caractéristiques et celles de ses personnages.
     *
     * @param building le bâtiment à inspecter
     * @throws IllegalArgumentException si le bâtiment est null
     */
    public void inspectBuilding(Building building) {
        inspectBuilding(building, System.out);
    }

    /**
     * Inspecte un bâtiment et affiche ses caractéristiques et celles de ses personnages.
     *
     * @param building le bâtiment à inspecter
     * @param out la sortie où afficher le résultat
     * @throws IllegalArgumentException si le bâtiment ou la sortie est null
     */
    public void inspectBuilding(Building building, PrintStream out) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        out.println(building.getCharacteristics());
        StringBuilder characters = building.getCharacteristicsCharacters();
        if (characters.isEmpty()) {
            out.println("  No characters inside.");
        } else {
            out.print(characters);
        }
    }

    /**
     * Demande l'entretien d'un bâtiment, pour améliorer sa propreté.
     *
     * @param building le bâtiment à entretenir
     * @throws IllegalArgumentException si le bâtiment est null ou déjà propre
     */
    public void requestMaintenance(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.maintainBuilding();
    }

    /**
     * Demande la réparation d'un bâtiment, pour améliorer sa durabilité.
     *
     * @param building le bâtiment à réparer
     * @throws IllegalArgumentException si le bâtiment est null ou déjà au maximum de sa durabilité
     */
    public void requestRepair(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.repairBuilding();
    }

    /**
     * Transfère un personnage d'un bâtiment à un autre.
     *
     * @param character le personnage à transférer
     * @param origin le bâtiment où se trouve le personnage
     * @param destination le bâtiment où il doit aller
     * @throws IllegalArgumentException si les deux bâtiments sont les mêmes, si le personnage n'est pas
     *         dans le bâtiment de départ, ou si le bâtiment d'arrivée le refuse
     */
    public void transferCharacter(Character character, Building origin, Building destination) {
        if (origin == destination || !origin.getLstCharacters().contains(character)) {
            throw new IllegalArgumentException("This character cannot be transferred");
        }
        destination.welcomeCharacter(character);
        if (origin.getLstCharacters().contains(character)) {
            origin.removeCharacter(character);
        }
    }

    /**
     * Compare deux bâtiments selon :
     * 1. l'ordre alphabétique du nom (sans tenir compte des majuscules, puis en en tenant compte),
     * 2. le degré de propreté croissant (le plus sale d'abord),
     * 3. la durabilité croissante (le plus fragile d'abord).
     *
     * @param first le premier bâtiment
     * @param second le second bâtiment
     * @return un nombre négatif si le premier vient avant, positif s'il vient après, 0 s'ils sont à égalité
     * @throws IllegalArgumentException si l'un des bâtiments est null
     */
    public static int compareBuildings(Building first, Building second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Buildings to compare cannot be null");
        }
        int nameComparison = first.getName().compareToIgnoreCase(second.getName());
        if (nameComparison != 0) {
            return nameComparison;
        }
        int exactNameComparison = first.getName().compareTo(second.getName());
        if (exactNameComparison != 0) {
            return exactNameComparison;
        }
        int cleanlinessComparison = Double.compare(first.getCleanlinessDegree(), second.getCleanlinessDegree());
        if (cleanlinessComparison != 0) {
            return cleanlinessComparison;
        }
        return Double.compare(first.getDurability(), second.getDurability());
    }

    /**
     * Trie sur place la liste de bâtiments donnée, avec le tri rapide (Quicksort).
     *
     * @param buildings la liste à trier, qui doit pouvoir être modifiée
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public void quickSortBuildings(List<Building> buildings) {
        validateBuildingList(buildings);
        if (buildings.size() <= 1) {
            return;
        }
        quickSort(buildings, 0, buildings.size() - 1);
    }

    /**
     * Donne une nouvelle liste avec les bâtiments triés par le tri rapide
     * (nom dans l'ordre alphabétique, puis propreté croissante, puis durabilité croissante).
     *
     * @param buildings les bâtiments à trier, qui ne sont pas modifiés
     * @return les bâtiments triés
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public List<Building> getSortedBuildings(List<Building> buildings) {
        validateBuildingList(buildings);
        List<Building> sorted = new ArrayList<>(buildings);
        quickSortBuildings(sorted);
        return sorted;
    }

    /**
     * Donne les bâtiments d'un lieu, triés.
     *
     * @param place le lieu
     * @return les bâtiments du lieu, triés
     * @throws IllegalArgumentException si le lieu est null
     */
    public List<Building> getSortedBuildings(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("Place cannot be null");
        }
        return getSortedBuildings(place.getBuildings());
    }

    /**
     * Donne les bâtiments de tous les lieux d'une zone, triés.
     *
     * @param zone la zone
     * @return les bâtiments de la zone, triés
     * @throws IllegalArgumentException si la zone est null
     */
    public List<Building> getSortedBuildings(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone cannot be null");
        }
        List<Building> allBuildings = new ArrayList<>();
        for (Place place : zone.getPlaces()) {
            allBuildings.addAll(place.getBuildings());
        }
        return getSortedBuildings(allBuildings);
    }

    /**
     * Met en forme les caractéristiques des bâtiments triés, un bâtiment numéroté par ligne.
     *
     * @param buildings les bâtiments à afficher
     * @return le texte à afficher
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public String formatSortedBuildingsCharacteristics(List<Building> buildings) {
        List<Building> sorted = getSortedBuildings(buildings);
        if (sorted.isEmpty()) {
            return "No buildings to display." + System.lineSeparator();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== Buildings (sorted by name, cleanliness, durability) ===").append(System.lineSeparator());
        for (int i = 0; i < sorted.size(); i++) {
            sb.append(i + 1).append(". ").append(sorted.get(i).getCharacteristics()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    /**
     * Affiche dans la console les caractéristiques des bâtiments triés.
     *
     * @param buildings les bâtiments à afficher
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public void displaySortedBuildingsCharacteristics(List<Building> buildings) {
        displaySortedBuildingsCharacteristics(buildings, System.out);
    }

    /**
     * Affiche les caractéristiques des bâtiments triés.
     *
     * @param buildings les bâtiments à afficher
     * @param out la sortie où afficher le résultat
     * @throws IllegalArgumentException si la sortie est null, ou si la liste est null ou contient null
     */
    public void displaySortedBuildingsCharacteristics(List<Building> buildings, PrintStream out) {
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        out.print(formatSortedBuildingsCharacteristics(buildings));
    }

    /**
     * Ouvre le menu du Père Noël pour tous les bâtiments d'une zone, dans la console.
     *
     * @param zone la zone dont on gère les bâtiments
     * @throws IllegalArgumentException si la zone est null
     */
    public void openMenu(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone cannot be null");
        }
        List<Building> allBuildings = new ArrayList<>();
        for (Place place : zone.getPlaces()) {
            allBuildings.addAll(place.getBuildings());
        }
        openMenu(allBuildings);
    }

    /**
     * Ouvre le menu du Père Noël pour une liste de bâtiments, dans la console.
     *
     * @param buildings les bâtiments à gérer
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public void openMenu(List<Building> buildings) {
        openMenu(buildings, new Scanner(System.in), System.out);
    }

    /**
     * Ouvre le menu du Père Noël dans la console, avec un nombre maximal d'actions.
     *
     * @param buildings les bâtiments à gérer
     * @param maximumActions le nombre maximal d'actions du Père Noël
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    public void openMenu(List<Building> buildings, int maximumActions) {
        openMenu(buildings, new Scanner(System.in), System.out, maximumActions);
    }

    /**
     * Ouvre le menu du Père Noël, sans limite d'actions.
     *
     * @param buildings les bâtiments à gérer
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher le menu
     * @throws IllegalArgumentException si un paramètre est null, ou si la liste contient null
     */
    public void openMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        openMenu(buildings, scanner, out, Integer.MAX_VALUE);
    }

    /**
     * Ouvre le menu du Père Noël. Il se répète jusqu'au choix 0, jusqu'à la fin de l'entrée
     * ou jusqu'au nombre maximal d'actions : 1 affiche les bâtiments triés, 2 inspecte un bâtiment,
     * 3 l'entretient, 4 le répare, 5 transfère un personnage, 6 affiche les personnages du village, 0 quitte.
     *
     * @param buildings les bâtiments à gérer
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher le menu
     * @param maximumActions le nombre maximal d'actions du Père Noël pendant cette unité de temps
     * @return vrai si le Père Noël quitte le village (choix 0 ou fin de l'entrée), faux si ses actions sont épuisées
     * @throws IllegalArgumentException si un paramètre est null, si la liste contient null,
     *         ou si le nombre d'actions est négatif
     */
    public boolean openMenu(List<Building> buildings, Scanner scanner, PrintStream out, int maximumActions) {
        validateBuildingList(buildings);
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        if (maximumActions < 0) {
            throw new IllegalArgumentException("Maximum actions cannot be negative");
        }

        int actions = 0;
        while (true) {
            if (actions >= maximumActions) {
                out.println("Action limit reached for this time interval.");
                return false;
            }
            out.println();
            out.println("=== Santa Claus Menu ===");
            out.println("1. Display building characteristics (sorted by name, cleanliness, durability)");
            out.println("2. Inspect a building");
            out.println("3. Maintain a building (cleanliness)");
            out.println("4. Repair a building (durability)");
            out.println("5. Transfer a character");
            out.println("6. Display the characters of the village");
            out.println("0. Exit");
            out.print("Choice: ");

            if (!scanner.hasNextLine()) {
                return true;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> displaySortedBuildingsCharacteristics(buildings, out);
                case "2" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        inspectBuilding(selected, out);
                        actions++;
                    }
                }
                case "3" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        try {
                            requestMaintenance(selected);
                            out.println("Building maintained: " + selected.getCharacteristics());
                        } catch (IllegalArgumentException e) {
                            out.println(e.getMessage());
                        }
                    }
                    actions++;
                }
                case "4" -> {
                    Building selected = selectBuildingFromMenu(buildings, scanner, out);
                    if (selected != null) {
                        try {
                            requestRepair(selected);
                            out.println("Building repaired: " + selected.getCharacteristics());
                        } catch (IllegalArgumentException e) {
                            out.println(e.getMessage());
                        }
                    }
                    actions++;
                }
                case "5" -> {
                    transferCharacterFromMenu(buildings, scanner, out);
                    actions++;
                }
                case "6" -> displayVillageCharacters(buildings, out);
                case "0" -> {
                    out.println("Exiting Santa Claus menu.");
                    return true;
                }
                default -> out.println("Invalid choice. Please enter a number between 0 and 6.");
            }
        }
    }

    /**
     * Affiche le nombre de personnages présents dans les bâtiments du village,
     * puis les personnages de chaque bâtiment occupé, dans l'ordre de tri des bâtiments.
     *
     * @param buildings les bâtiments du village
     * @param out la sortie où afficher le résultat
     * @throws IllegalArgumentException si la sortie est null, ou si la liste est null ou contient null
     */
    public void displayVillageCharacters(List<Building> buildings, PrintStream out) {
        if (out == null) {
            throw new IllegalArgumentException("Output stream cannot be null");
        }
        List<Building> sorted = getSortedBuildings(buildings);
        int count = 0;
        for (Building building : sorted) {
            count += building.getNbCharacters();
        }
        out.println("=== Characters of the village: " + count + " ===");
        for (Building building : sorted) {
            if (building.getNbCharacters() > 0) {
                out.println(building.getName() + ":");
                out.print(building.getCharacteristicsCharacters());
            }
        }
    }

    /**
     * Choix 5 du menu : fait choisir le bâtiment de départ, le personnage, puis le bâtiment d'arrivée,
     * et transfère le personnage. Un transfert impossible affiche un message au lieu d'arrêter le menu.
     *
     * @param buildings les bâtiments parmi lesquels choisir
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher les messages
     */
    private void transferCharacterFromMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        Building origin = selectBuildingFromMenu(buildings, scanner, out);
        if (origin == null) {
            return;
        }
        Character character = selectCharacterFromMenu(origin, scanner, out);
        if (character == null) {
            return;
        }
        Building destination = selectBuildingFromMenu(buildings, scanner, out);
        if (destination == null) {
            return;
        }
        try {
            transferCharacter(character, origin, destination);
            out.println(character.getName() + " has been transferred.");
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    /**
     * Fait choisir un personnage d'un bâtiment par son numéro.
     *
     * @param building le bâtiment où choisir
     * @param scanner l'entrée où lire le numéro
     * @param out la sortie où afficher la liste
     * @return le personnage choisi, ou null si le bâtiment est vide ou si le numéro n'est pas valide
     */
    private Character selectCharacterFromMenu(Building building, Scanner scanner, PrintStream out) {
        List<Character> characters = building.getLstCharacters();
        if (characters.isEmpty()) {
            out.println("No characters inside.");
            return null;
        }
        for (int i = 0; i < characters.size(); i++) {
            out.println((i + 1) + ". " + characters.get(i).getName());
        }
        out.print("Select character number (1-" + characters.size() + "): ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= characters.size()) {
                out.println("Invalid character number.");
                return null;
            }
            return characters.get(index);
        } catch (NumberFormatException e) {
            out.println("Please enter a valid number.");
            return null;
        }
    }

    /**
     * Affiche les bâtiments triés et en fait choisir un par son numéro.
     *
     * @param buildings les bâtiments parmi lesquels choisir
     * @param scanner l'entrée où lire le numéro
     * @param out la sortie où afficher la liste
     * @return le bâtiment choisi, ou null s'il n'y a aucun bâtiment ou si le numéro n'est pas valide
     */
    private Building selectBuildingFromMenu(List<Building> buildings, Scanner scanner, PrintStream out) {
        List<Building> sorted = getSortedBuildings(buildings);
        if (sorted.isEmpty()) {
            out.println("No buildings available.");
            return null;
        }
        displaySortedBuildingsCharacteristics(sorted, out);
        out.print("Select building number (1-" + sorted.size() + "): ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= sorted.size()) {
                out.println("Invalid building number.");
                return null;
            }
            return sorted.get(index);
        } catch (NumberFormatException e) {
            out.println("Please enter a valid number.");
            return null;
        }
    }

    /**
     * Vérifie que la liste de bâtiments existe et ne contient pas null.
     *
     * @param buildings la liste à vérifier
     * @throws IllegalArgumentException si la liste est null ou contient null
     */
    private void validateBuildingList(List<Building> buildings) {
        if (buildings == null) {
            throw new IllegalArgumentException("Buildings list cannot be null");
        }
        for (Building building : buildings) {
            if (building == null) {
                throw new IllegalArgumentException("Buildings list cannot contain null elements");
            }
        }
    }

    /**
     * Tri rapide récursif d'une partie de la liste, entre deux positions.
     *
     * @param buildings la liste à trier
     * @param low la première position de la partie à trier
     * @param high la dernière position de la partie à trier
     */
    private void quickSort(List<Building> buildings, int low, int high) {
        if (low < high) {
            int partitionIndex = partition(buildings, low, high);
            quickSort(buildings, low, partitionIndex);
            quickSort(buildings, partitionIndex + 1, high);
        }
    }

    /**
     * Partition de Hoare : place à gauche les bâtiments qui viennent avant le pivot (pris au milieu)
     * et à droite ceux qui viennent après.
     *
     * @param buildings la liste à partitionner
     * @param low la première position de la partie
     * @param high la dernière position de la partie
     * @return la position qui sépare les deux parties
     */
    private int partition(List<Building> buildings, int low, int high) {
        Building pivot = buildings.get(low + (high - low) / 2);
        int i = low - 1;
        int j = high + 1;
        while (true) {
            do {
                i++;
            } while (compareBuildings(buildings.get(i), pivot) < 0);

            do {
                j--;
            } while (compareBuildings(buildings.get(j), pivot) > 0);

            if (i >= j) {
                return j;
            }
            Building temp = buildings.get(i);
            buildings.set(i, buildings.get(j));
            buildings.set(j, temp);
        }
    }
}
