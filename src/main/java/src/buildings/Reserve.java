package src.buildings;


import src.modules.Food;
import src.characters.Character;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Réserve : bâtiment qui ne peut accueillir aucun personnage et qui stocke de la nourriture
 * en quantité limitée par sa capacité. Elle ne se salit pas et n'a pas besoin d'entretien.
 */
public class Reserve extends Building {

	/**
	 * Nourriture stockée, avec la quantité de chaque sorte.
	 */
	private Map<Food, Integer> inventory;

    /**
     * Crée une réserve, remplie avec la nourriture de départ.
     *
     * @param surface la superficie de la réserve
     * @param capacity la quantité maximale de nourriture
     * @param inventory les nourritures de départ
     * @param quantity la quantité de départ de chaque nourriture
     * @throws IllegalArgumentException si la liste est null, si la quantité n'est pas positive
     *         ou si la capacité serait dépassée
     */
    public Reserve(float surface, int capacity, List<Food> inventory, int quantity) {
        super(surface, capacity);
        this.inventory = new HashMap<>();
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null");
        }
        for (Food food : inventory) {
            if (food != null) {
                addFood(food, quantity);
            }
        }
    }

    /**
     * Refuse tout personnage : la réserve ne peut accueillir personne.
     *
     * @param c le personnage qui veut entrer
     * @throws IllegalArgumentException toujours
     */
    @Override
    public void welcomeCharacter(Character c) {
    	throw new IllegalArgumentException("The reserve cannot accommodate anyone");
    }

    /**
     * Ajoute une quantité d'une nourriture à la réserve.
     *
     * @param food la nourriture à stocker
     * @param quantity la quantité à ajouter, plus grande que 0
     * @throws IllegalArgumentException si la nourriture est null, si la quantité n'est pas positive
     *         ou si la capacité serait dépassée
     */
    public void addFood(Food food, int quantity) {
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        if (inventory.values().stream().mapToInt(Integer::intValue).sum() + quantity > getCapacity()) {
            throw new IllegalArgumentException("Storage capacity exceeded");
        }

        inventory.merge(food, quantity, Integer::sum);
    }

    /**
     * Donne la nourriture stockée, avec la quantité de chaque sorte. La table ne peut pas être modifiée.
     *
     * @return le stock de nourriture
     */
    public Map<Food, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }

    /**
     * Donne la quantité stockée d'une nourriture.
     *
     * @param food la nourriture cherchée
     * @return la quantité, 0 si elle n'est pas stockée
     * @throws IllegalArgumentException si la nourriture est null
     */
    public int getFoodQuantity(Food food) {
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null");
        }
        return inventory.getOrDefault(food, 0);
    }

    /**
     * Donne la baisse de propreté à chaque dégradation : 0, car la réserve ne se salit pas.
     *
     * @return la baisse de propreté
     */
    @Override
    protected int getDegradationRate() {
        return 0;
    }

    /**
     * Refuse l'entretien : la réserve n'en a pas besoin.
     *
     * @throws IllegalArgumentException toujours
     */
    @Override
    public void maintainBuilding() {
        throw new IllegalArgumentException("The reserve requires no maintenance");
    }
}
