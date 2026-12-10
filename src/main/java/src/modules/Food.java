package src.modules;

/**
 * Nourriture que les personnages peuvent manger pour calmer leur faim.
 * Chaque sorte de nourriture a sa propre valeur nutritive. Les sucres d'orge et les bonbons sont des friandises.
 */
public class Food {

    /**
     * Biscuit.
     */
    public static final Food COOKIE = new Food("cookie", 10, false);

    /**
     * Chocolat chaud.
     */
    public static final Food HOT_CHOCOLATE = new Food("hot chocolate", 15, false);

    /**
     * Guimauve.
     */
    public static final Food MARSHMALLOW = new Food("marshmallow", 5, false);

    /**
     * Gruau d'avoine.
     */
    public static final Food OATMEAL = new Food("oatmeal", 20, false);

    /**
     * Sucre d'orge, une friandise.
     */
    public static final Food CANDY_CANE = new Food("candy cane", 8, true);

    /**
     * Bonbon, une friandise.
     */
    public static final Food CANDY = new Food("candy", 5, true);

    /**
     * Nom de la nourriture.
     */
    private final String name;

    /**
     * Valeur nutritive : la faim que la nourriture calme.
     */
    private final int nutritionalValue;

    /**
     * Vrai si la nourriture est une friandise.
     */
    private final boolean treat;

    /**
     * Crée une nourriture sans nom particulier, qui n'est pas une friandise.
     *
     * @param nutritionalValue la valeur nutritive, positive ou nulle
     * @throws IllegalArgumentException si la valeur nutritive est négative
     */
    public Food(int nutritionalValue) {
        this("food", nutritionalValue, false);
    }

    /**
     * Crée une nourriture qui n'est pas une friandise.
     *
     * @param name le nom de la nourriture
     * @param nutritionalValue la valeur nutritive, positive ou nulle
     * @throws IllegalArgumentException si le nom est vide ou la valeur nutritive négative
     */
    public Food(String name, int nutritionalValue) {
        this(name, nutritionalValue, false);
    }

    /**
     * Crée une nourriture.
     *
     * @param name le nom de la nourriture
     * @param nutritionalValue la valeur nutritive, positive ou nulle
     * @param treat vrai si c'est une friandise
     * @throws IllegalArgumentException si le nom est vide ou la valeur nutritive négative
     */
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

    /**
     * Donne le nom de la nourriture.
     *
     * @return le nom
     */
    public String getName() {
        return this.name;
    }

    /**
     * Donne la valeur nutritive de la nourriture.
     *
     * @return la valeur nutritive
     */
    public int getNutritionalValue() {
        return this.nutritionalValue;
    }

    /**
     * Donne la valeur nutritive de la nourriture (comme {@link #getNutritionalValue()}).
     *
     * @return la valeur nutritive
     */
    public int getNutritiveValue() {
        return this.nutritionalValue;
    }

    /**
     * Indique si la nourriture est une friandise.
     *
     * @return vrai pour une friandise
     */
    public boolean isTreat() {
        return this.treat;
    }

    /**
     * Donne le nom de la nourriture.
     *
     * @return le nom
     */
    @Override
    public String toString() {
        return this.name;
    }
}
