package src;

import org.junit.jupiter.api.Test;
import src.modules.food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class foodTest {

    @Test
    void eachFoodHasItsOwnNutritionalValue() {
        assertEquals(10, food.COOKIE.getNutritionalValue());
        assertEquals(15, food.HOT_CHOCOLATE.getNutritionalValue());
        assertEquals(5, food.MARSHMALLOW.getNutritionalValue());
        assertEquals(20, food.OATMEAL.getNutritionalValue());
        assertEquals(8, food.CANDY_CANE.getNutritionalValue());
        assertEquals(5, food.CANDY.getNutritionalValue());
    }

    @Test
    void onlyCandyCaneAndCandyAreTreats() {
        assertTrue(food.CANDY_CANE.isTreat());
        assertTrue(food.CANDY.isTreat());
        assertFalse(food.COOKIE.isTreat());
        assertFalse(food.HOT_CHOCOLATE.isTreat());
        assertFalse(food.MARSHMALLOW.isTreat());
        assertFalse(food.OATMEAL.isTreat());
    }

    @Test
    void customFoodIsNotATreatByDefault() {
        food cookie = new food("cookie", 50);
        assertEquals("cookie", cookie.getName());
        assertEquals(50, cookie.getNutritionalValue());
        assertFalse(cookie.isTreat());
    }

    @Test
    void foodIsShownByItsName() {
        assertEquals("gruau d'avoine", food.OATMEAL.toString());
    }

    @Test
    void rejectsEmptyNameOrNegativeValue() {
        assertThrows(IllegalArgumentException.class, () -> new food(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> new food(null, 10));
        assertThrows(IllegalArgumentException.class, () -> new food("bonbon", -1));
    }
}
