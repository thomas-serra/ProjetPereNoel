package src;

import org.junit.jupiter.api.Test;
import src.modules.Food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la nourriture : chaque sorte a sa valeur nutritive, et certaines sont des friandises.
 * Les sortes connues sont des constantes de {@code Food}, et on peut en créer d'autres.
 */
class FoodTest {

    /**
     * Vérifie la valeur nutritive de chaque sorte de nourriture.
     * Les valeurs sont écrites une seule fois, dans les constantes ; le test vérifie qu'aucune n'a été mal recopiée.
     */
    @Test
    void eachFoodHasItsOwnNutritionalValue() {
        assertEquals(10, Food.COOKIE.getNutritionalValue());
        assertEquals(15, Food.HOT_CHOCOLATE.getNutritionalValue());
        assertEquals(5, Food.MARSHMALLOW.getNutritionalValue());
        assertEquals(20, Food.OATMEAL.getNutritionalValue());
        assertEquals(8, Food.CANDY_CANE.getNutritionalValue());
        assertEquals(5, Food.CANDY.getNutritionalValue());
    }

    /**
     * Vérifie que seuls les sucres d'orge et les bonbons sont des friandises.
     * Une friandise est marquée par un booléen et pas par une sous-classe, ce qui garde une seule classe simple.
     */
    @Test
    void onlyCandyCaneAndCandyAreTreats() {
        assertTrue(Food.CANDY_CANE.isTreat());
        assertTrue(Food.CANDY.isTreat());
        assertFalse(Food.COOKIE.isTreat());
        assertFalse(Food.HOT_CHOCOLATE.isTreat());
        assertFalse(Food.MARSHMALLOW.isTreat());
        assertFalse(Food.OATMEAL.isTreat());
    }

    /**
     * Vérifie qu'une nourriture créée sans le préciser n'est pas une friandise, et garde son nom et sa valeur.
     * Le constructeur court met {@code treat} à faux par défaut ;
     * le test vérifie aussi que {@code getNutritiveValue()} et {@code getNutritionalValue()} donnent la même valeur.
     */
    @Test
    void customFoodIsNotATreatByDefault() {
        Food cookie = new Food("cookie", 50);
        assertEquals("cookie", cookie.getName());
        assertEquals(50, cookie.getNutritionalValue());
        assertEquals(50, cookie.getNutritiveValue());
        assertFalse(cookie.isTreat());
    }

    /**
     * Vérifie qu'une nourriture s'affiche par son nom.
     * {@code toString()} rend seulement le nom, pour un affichage lisible dans la console.
     */
    @Test
    void foodIsShownByItsName() {
        assertEquals("oatmeal", Food.OATMEAL.toString());
    }

    /**
     * Vérifie qu'on ne peut pas créer une nourriture sans nom ou avec une valeur nutritive négative.
     * Les valeurs sont vérifiées dans le constructeur, pour qu'aucune nourriture fausse ne puisse exister.
     */
    @Test
    void rejectsEmptyNameOrNegativeValue() {
        assertThrows(IllegalArgumentException.class, () -> new Food(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> new Food(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new Food("candy", -1));
    }
}
