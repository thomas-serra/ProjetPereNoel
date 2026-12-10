package src.buildings;


import src.modules.Food;
import src.characters.Character;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Reserve extends Building {

	private Map<Food, Integer> inventory;

    public Reserve(float surface, int capacity, List<Food> inventory, int quantity) {
        super(surface, capacity);
        this.inventory = new HashMap<>();
    }

    @Override
    public void welcomeCharacter(Character c) {
    	throw new IllegalArgumentException("The reserve cannot accommodate anyone");
    }

    public void addFood(Food food, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        if (inventory.values().stream().mapToInt(Integer::intValue).sum() + quantity > getCapacity()) {
            throw new IllegalArgumentException("Storage capacity exceeded");
        }

        inventory.merge(food, quantity, Integer::sum);
    }

    @Override
    protected int getDegradationRate() {
        return 0;
    }

    @Override
    public void maintainBuilding() {
        throw new IllegalArgumentException("The reserve requires no maintenance");
    }
}
