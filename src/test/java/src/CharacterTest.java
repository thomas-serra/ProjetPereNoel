package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import src.characters.Character;
import src.characters.Character.Direction;
import src.characters.Character.Sex;
import src.modules.Food;

import static org.junit.jupiter.api.Assertions.*;

// Each nested class tests one characteristic, with a fresh character and a reset magic total.
class CharacterTest {

    // Minimal concrete character, only used for testing.
    static class TestElf extends Character {
        TestElf(String name, Sex sex, int age) {
            super(name, sex, age);
        }

        @Override
        public String sound() {
            return getName() + " sings a jingle";
        }
    }

    // Behaves like a visiting child: its Christmas magic counts double.
    static class TestChild extends Character {
        TestChild(String name, Sex sex, int age) {
            super(name, sex, age);
        }

        @Override
        public String sound() {
            return getName() + " laughs";
        }

        @Override
        protected int getMagicMultiplier() {
            return 2;
        }
    }

    private Character hero;

    @BeforeEach
    void setUp() {
        Character.resetTotalMagic();
        hero = new TestElf("Buddy", Sex.MALE, 30);
    }

    @Nested
    class Identity {
        @Test
        void storesNameSexAndAge() {
            assertEquals("Buddy", hero.getName());
            assertEquals(Sex.MALE, hero.getSex());
            assertEquals(30, hero.getAge());
        }

        @Test
        void settersUpdateValues() {
            hero.setName("Jovie");
            hero.setSex(Sex.FEMALE);
            hero.setAge(12);
            assertEquals("Jovie", hero.getName());
            assertEquals(Sex.FEMALE, hero.getSex());
            assertEquals(12, hero.getAge());
        }

        @Test
        void rejectsInvalidValues() {
            assertThrows(IllegalArgumentException.class, () -> hero.setName(" "));
            assertThrows(IllegalArgumentException.class, () -> hero.setSex(null));
            assertThrows(IllegalArgumentException.class, () -> hero.setAge(-1));
        }
    }

    @Nested
    class Sound {
        @Test
        void usesTheSubclassSound() {
            assertTrue(hero.sound().contains("Buddy"));
        }

        @Test
        void differsBetweenKindsOfCharacters() {
            Character child = new TestChild("Buddy", Sex.MALE, 8);
            assertNotEquals(hero.sound(), child.sound());
        }
    }

    @Nested
    class Hunger {
        @Test
        void startsFull() {
            assertEquals(Character.MAX_LEVEL, hero.getHungerLevel());
            assertFalse(hero.isHungry());
        }

        @Test
        void decreasesWithActivity() {
            assertTrue(hero.doActivity(false));
            assertEquals(Character.MAX_LEVEL - Character.ACTION_COST, hero.getHungerLevel());
        }

        @Test
        void hungryCharacterStopsActivityUntilItEats() {
            while (!hero.isHungry()) {
                hero.sleep();
                hero.rest();     // keep tiredness under control
                hero.wakeUp();
                hero.doActivity(false);
            }
            assertTrue(hero.isHungry());
            assertFalse(hero.canAct());
            assertFalse(hero.doActivity(false));
            assertFalse(hero.move(Direction.UP));

            assertTrue(hero.eat(new Food(50)));
            assertFalse(hero.isHungry());
            assertTrue(hero.doActivity(false));
        }

        @Test
        void eatingRestoresHungerWithoutExceedingMax() {
            hero.doActivity(false);
            hero.eat(new Food(1000));
            assertEquals(Character.MAX_LEVEL, hero.getHungerLevel());
        }

        @Test
        void cannotEatWhileSleeping() {
            hero.doActivity(false);
            int before = hero.getHungerLevel();
            hero.sleep();
            assertFalse(hero.eat(new Food(10)));
            assertEquals(before, hero.getHungerLevel());
        }
    }

    @Nested
    class Tiredness {
        @Test
        void startsRested() {
            assertEquals(Character.MAX_LEVEL, hero.getTiredLevel());
            assertFalse(hero.isTired());
        }

        @Test
        void decreasesWithMovement() {
            hero.move(Direction.UP);
            assertEquals(Character.MAX_LEVEL - Character.ACTION_COST, hero.getTiredLevel());
        }

        @Test
        void tiredCharacterStopsActivityUntilItRests() {
            while (!hero.isTired()) {
                hero.eat(new Food(Character.MAX_LEVEL)); // keep hunger under control
                hero.doActivity(false);
            }
            assertTrue(hero.isTired());
            assertFalse(hero.move(Direction.UP));

            hero.sleep();
            hero.rest();
            hero.wakeUp();
            assertFalse(hero.isTired());
            assertTrue(hero.move(Direction.UP));
        }

        @Test
        void restRestoresEnergyOnlyWhileSleeping() {
            hero.doActivity(false);
            assertFalse(hero.rest());
            hero.sleep();
            assertTrue(hero.rest());
            assertEquals(Character.MAX_LEVEL, hero.getTiredLevel());
        }

        @Test
        void cannotActWhileSleeping() {
            hero.sleep();
            assertTrue(hero.isSleeping());
            assertFalse(hero.doActivity(false));
            hero.wakeUp();
            assertFalse(hero.isSleeping());
            assertTrue(hero.doActivity(false));
        }
    }

    @Nested
    class Movement {
        @Test
        void startsAtOrigin() {
            assertEquals(0, hero.getX());
            assertEquals(0, hero.getY());
        }

        @Test
        void movesInEachDirection() {
            hero.move(Direction.RIGHT);
            assertEquals(1, hero.getX());
            hero.move(Direction.LEFT);
            assertEquals(0, hero.getX());
            hero.move(Direction.UP);
            assertEquals(1, hero.getY());
            hero.move(Direction.DOWN);
            assertEquals(0, hero.getY());
        }

        @Test
        void cannotMoveWhileSleeping() {
            hero.sleep();
            assertFalse(hero.move(Direction.UP));
            assertEquals(0, hero.getY());
        }
    }

    @Nested
    class Eating {
        @Test
        void addsNutritionalValue() {
            hero.doActivity(false);
            hero.doActivity(false); // hunger = 90
            hero.eat(new Food(4));
            assertEquals(94, hero.getHungerLevel());
        }
    }

    @Nested
    class ChristmasMagic {
        @Test
        void startsWithInitialTotal() {
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
            assertFalse(Character.isGameLost());
        }

        @Test
        void increaseAndDecreaseUpdateIndicatorAndTotal() {
            hero.increaseMagic();
            assertEquals(1, hero.getMagicIndicator());
            assertEquals(Character.INITIAL_TOTAL_MAGIC + 1, Character.getTotalMagic());
            hero.decreaseMagic();
            assertEquals(0, hero.getMagicIndicator());
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
        }

        @Test
        void ownActivityGivesMagic() {
            hero.doActivity(true);
            assertEquals(Character.INITIAL_TOTAL_MAGIC + Character.OWN_ACTIVITY_MAGIC_GAIN,
                    Character.getTotalMagic());
        }

        @Test
        void otherActivityGivesNoMagic() {
            hero.doActivity(false);
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
        }

        @Test
        void magicCountsDoubleForCharactersWithMultiplierTwo() {
            Character child = new TestChild("Tim", Sex.MALE, 8);
            child.doActivity(true);
            assertEquals(Character.INITIAL_TOTAL_MAGIC + 2 * Character.OWN_ACTIVITY_MAGIC_GAIN,
                    Character.getTotalMagic());
        }

        @Test
        void gameIsLostWhenTotalReachesZero() {
            Character.setTotalMagic(0);
            assertTrue(Character.isGameLost());
        }

        @Test
        void totalNeverGoesBelowZero() {
            hero.setMagicIndicator(-50);
            assertEquals(0, Character.getTotalMagic());
            assertTrue(Character.isGameLost());
        }
    }
}
