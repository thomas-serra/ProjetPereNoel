package src.modules;

public class food {

    public static final food COOKIE = new food("biscuit", 10, false);
    public static final food HOT_CHOCOLATE = new food("chocolat chaud", 15, false);
    public static final food MARSHMALLOW = new food("guimauve", 5, false);
    public static final food OATMEAL = new food("gruau d'avoine", 20, false);
    public static final food CANDY_CANE = new food("sucre d'orge", 8, true);
    public static final food CANDY = new food("bonbon", 5, true);

    private final String name;
    private final int nutritionalValue;
    private final boolean treat;

    public food(String name, int nutritionalValue) {
        this(name, nutritionalValue, false);
    }

    public food(String name, int nutritionalValue, boolean treat) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("La nourriture doit avoir un nom");
        }
        if (nutritionalValue < 0) {
            throw new IllegalArgumentException("La valeur nutritive ne peut pas être négative");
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

    public boolean isTreat() {
        return this.treat;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
