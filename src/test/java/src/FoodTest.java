package src;

import org.junit.jupiter.api.Test;
import src.modules.Food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodTest {

    @Test
    void eachFoodHasItsOwnNutritionalValue() {
        assertEquals(10, Food.COOKIE.getNutritionalValue());
        assertEquals(15, Food.HOT_CHOCOLATE.getNutritionalValue());
        assertEquals(5, Food.MARSHMALLOW.getNutritionalValue());
        assertEquals(20, Food.OATMEAL.getNutritionalValue());
        assertEquals(8, Food.CANDY_CANE.getNutritionalValue());
        assertEquals(5, Food.CANDY.getNutritionalValue());
    }

    @Test
    void onlyCandyCaneAndCandyAreTreats() {
        assertTrue(Food.CANDY_CANE.isTreat());
        assertTrue(Food.CANDY.isTreat());
        assertFalse(Food.COOKIE.isTreat());
        assertFalse(Food.HOT_CHOCOLATE.isTreat());
        assertFalse(Food.MARSHMALLOW.isTreat());
        assertFalse(Food.OATMEAL.isTreat());
    }

    @Test
    void customFoodIsNotATreatByDefault() {
        Food cookie = new Food("cookie", 50);
        assertEquals("cookie", cookie.getName());
        assertEquals(50, cookie.getNutritionalValue());
        assertEquals(50, cookie.getNutritiveValue());
        assertFalse(cookie.isTreat());
    }

    @Test
    void foodIsShownByItsName() {
        assertEquals("oatmeal", Food.OATMEAL.toString());
    }

    @Test
    void rejectsEmptyNameOrNegativeValue() {
        assertThrows(IllegalArgumentException.class, () -> new Food(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> new Food(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new Food("candy", -1));
    }
}
