package src.modules;

public class Food {

    public static final Food COOKIE = new Food("cookie", 10, false);
    public static final Food HOT_CHOCOLATE = new Food("hot chocolate", 15, false);
    public static final Food MARSHMALLOW = new Food("marshmallow", 5, false);
    public static final Food OATMEAL = new Food("oatmeal", 20, false);
    public static final Food CANDY_CANE = new Food("candy cane", 8, true);
    public static final Food CANDY = new Food("candy", 5, true);

    private final String name;
    private final int nutritionalValue;
    private final boolean treat;

    public Food(int nutritionalValue) {
        this("food", nutritionalValue, false);
    }

    public Food(String name, int nutritionalValue) {
        this(name, nutritionalValue, false);
    }

    public Food(String name, int nutritionalValue, boolean treat) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Food must have a name");
        }
        if (nutritionalValue < 0) {
            throw new IllegalArgumentException("Nutritional value cannot be negative");
        }
        this.name = name;
        this.nutritionalValue = nutritionalValue;
        this.treat = treat;
    }

    public String getName() {
        return this.name;
    }

    public int getNutritionalValue() {
        return this.nutritionalValue;
    }

    public int getNutritiveValue() {
        return this.nutritionalValue;
    }

    public boolean isTreat() {
        return this.treat;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
