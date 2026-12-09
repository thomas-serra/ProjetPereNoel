package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character;
import src.characters.Character.Sex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharacterTest {
    private Character character;

    @BeforeEach
    void setUp() {
        character = new Character("Buddy", Sex.MALE, 30);
    }

    @Test
    void storesNameSexAndAge() {
        assertEquals("Buddy", character.getName());
        assertEquals(Sex.MALE, character.getSex());
        assertEquals(30, character.getAge());
    }

    @Test
    void settersChangeNameSexAndAge() {
        character.setName("Jovie");
        character.setSex(Sex.FEMALE);
        character.setAge(12);
        assertEquals("Jovie", character.getName());
        assertEquals(Sex.FEMALE, character.getSex());
        assertEquals(12, character.getAge());
    }

    @Test
    void increasingMagicRaisesIndicatorAndTotal() {
        int total = Character.getTotalMagic();
        character.increaseMagicLevel();
        assertEquals(1, character.getMagicIndicator());
        assertEquals(total + 1, Character.getTotalMagic());
    }

    @Test
    void decreasingMagicLowersIndicatorAndTotal() {
        character.setMagicIndicator(5);
        int total = Character.getTotalMagic();
        character.decreaseMagicIndicator();
        assertEquals(4, character.getMagicIndicator());
        assertEquals(total - 1, Character.getTotalMagic());
    }

    @Test
    void settingMagicUpdatesTotalByTheDifference() {
        int total = Character.getTotalMagic();
        character.setMagicIndicator(7);
        assertEquals(total + 7, Character.getTotalMagic());
        character.setMagicIndicator(3);
        assertEquals(total + 3, Character.getTotalMagic());
    }

    @Test
    void activityGivesMagicToTheVillage() {
        int total = Character.getTotalMagic();
        character.activity(true);
        assertEquals(total + 5, Character.getTotalMagic());
    }

    @Test
    void restGivesNoMagic() {
        int total = Character.getTotalMagic();
        character.activity(false);
        assertEquals(total, Character.getTotalMagic());
    }

    @Test
    void toStringShowsTheName() {
        assertTrue(character.toString().contains("Buddy"));
    }
}
