package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import src.characters.Character;
import src.characters.Character.Direction;
import src.characters.Character.Sex;
import src.modules.Food;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des caractéristiques communes à tous les personnages, rangés par thème dans des classes imbriquées.
 * Avant chaque test, un nouveau personnage est créé et la magie totale est remise à sa valeur de départ.
 */
class CharacterTest {

    /**
     * Personnage simple, utilisé seulement pour les tests.
     */
    static class TestElf extends Character {
        /**
         * Crée le personnage de test.
         *
         * @param name le nom
         * @param sex le sexe
         * @param age l'âge
         */
        TestElf(String name, Sex sex, int age) {
            super(name, sex, age);
        }

        @Override
        public String sound() {
            return getName() + " sings a jingle";
        }
    }

    /**
     * Personnage de test dont la magie compte double, comme un enfant visiteur.
     */
    static class TestChild extends Character {
        /**
         * Crée le personnage de test.
         *
         * @param name le nom
         * @param sex le sexe
         * @param age l'âge
         */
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

    /**
     * Remet la magie totale à sa valeur de départ et crée un nouveau personnage.
     * La magie totale est {@code static}, donc partagée entre les tests : sans cette remise à zéro, ils se gêneraient.
     */
    @BeforeEach
    void setUp() {
        Character.resetTotalMagic();
        hero = new TestElf("Buddy", Sex.MALE, 30);
    }

    /**
     * Tests du nom, du sexe et de l'âge.
     */
    @Nested
    class Identity {
        /**
         * Vérifie que le personnage garde le nom, le sexe et l'âge donnés à sa création.
         * Le constructeur passe par les setters, pour que les contrôles soient écrits une seule fois.
         */
        @Test
        void storesNameSexAndAge() {
            assertEquals("Buddy", hero.getName());
            assertEquals(Sex.MALE, hero.getSex());
            assertEquals(30, hero.getAge());
        }

        /**
         * Vérifie qu'on peut changer le nom, le sexe et l'âge.
         * Les attributs sont privés ; les setters sont le seul moyen de les changer.
         */
        @Test
        void settersUpdateValues() {
            hero.setName("Jovie");
            hero.setSex(Sex.FEMALE);
            hero.setAge(12);
            assertEquals("Jovie", hero.getName());
            assertEquals(Sex.FEMALE, hero.getSex());
            assertEquals(12, hero.getAge());
        }

        /**
         * Vérifie qu'un nom vide, un sexe null ou un âge négatif sont refusés.
         * Les setters lèvent une exception, pour qu'un personnage n'ait jamais une valeur impossible.
         */
        @Test
        void rejectsInvalidValues() {
            assertThrows(IllegalArgumentException.class, () -> hero.setName(" "));
            assertThrows(IllegalArgumentException.class, () -> hero.setSex(null));
            assertThrows(IllegalArgumentException.class, () -> hero.setAge(-1));
        }
    }

    /**
     * Tests du son émis par les personnages.
     */
    @Nested
    class Sound {
        /**
         * Vérifie que le personnage émet le son de sa propre sorte.
         * {@code sound()} est redéfinie dans les sous-classes (polymorphisme) ; le test vérifie que c'est la bonne version qui est appelée.
         */
        @Test
        void usesTheSubclassSound() {
            assertTrue(hero.sound().contains("Buddy"));
        }

        /**
         * Vérifie que deux sortes de personnages n'émettent pas le même son.
         * Chaque sous-classe a sa propre redéfinition ; le test vérifie qu'elles ne se mélangent pas.
         */
        @Test
        void differsBetweenKindsOfCharacters() {
            Character child = new TestChild("Buddy", Sex.MALE, 8);
            assertNotEquals(hero.sound(), child.sound());
        }
    }

    /**
     * Tests de la faim.
     */
    @Nested
    class Hunger {
        /**
         * Vérifie qu'un nouveau personnage est rassasié.
         * Le niveau de faim commence à {@code MAX_LEVEL} (100 = rassasié).
         */
        @Test
        void startsFull() {
            assertEquals(Character.MAX_LEVEL, hero.getHungerLevel());
            assertFalse(hero.isHungry());
        }

        /**
         * Vérifie que le niveau de faim baisse avec une activité.
         * Chaque action appelle {@code spendEnergy()}, qui retire {@code ACTION_COST} à la faim et à la fatigue.
         */
        @Test
        void decreasesWithActivity() {
            assertTrue(hero.doActivity(false));
            assertEquals(Character.MAX_LEVEL - Character.ACTION_COST, hero.getHungerLevel());
        }

        /**
         * Vérifie qu'un personnage affamé ne peut plus agir tant qu'il n'a pas mangé.
         * Toutes les actions passent par {@code canAct()}, qui regarde la faim ; le blocage est donc écrit à un seul endroit.
         */
        @Test
        void hungryCharacterStopsActivityUntilItEats() {
            while (!hero.isHungry()) {
                hero.sleep();
                hero.rest();     // garde la fatigue sous contrôle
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

        /**
         * Vérifie que manger fait remonter le niveau de faim sans dépasser le maximum.
         * {@code eat()} utilise {@code Math.min} avec {@code MAX_LEVEL}, pour rester dans les bornes.
         */
        @Test
        void eatingRestoresHungerWithoutExceedingMax() {
            hero.doActivity(false);
            hero.eat(new Food(1000));
            assertEquals(Character.MAX_LEVEL, hero.getHungerLevel());
        }

        /**
         * Vérifie qu'un personnage qui dort ne peut pas manger.
         * {@code eat()} renvoie faux au lieu de lever une exception, car dormir est un état normal.
         */
        @Test
        void cannotEatWhileSleeping() {
            hero.doActivity(false);
            int before = hero.getHungerLevel();
            hero.sleep();
            assertFalse(hero.eat(new Food(10)));
            assertEquals(before, hero.getHungerLevel());
        }
    }

    /**
     * Tests de la fatigue.
     */
    @Nested
    class Tiredness {
        /**
         * Vérifie qu'un nouveau personnage est reposé.
         * Le niveau de fatigue commence à {@code MAX_LEVEL} (100 = reposé).
         */
        @Test
        void startsRested() {
            assertEquals(Character.MAX_LEVEL, hero.getTiredLevel());
            assertFalse(hero.isTired());
        }

        /**
         * Vérifie que se déplacer fatigue le personnage.
         * Se déplacer appelle aussi {@code spendEnergy()}, comme les activités.
         */
        @Test
        void decreasesWithMovement() {
            hero.move(Direction.UP);
            assertEquals(Character.MAX_LEVEL - Character.ACTION_COST, hero.getTiredLevel());
        }

        /**
         * Vérifie qu'un personnage épuisé ne peut plus agir tant qu'il ne s'est pas reposé.
         * {@code canAct()} regarde aussi la fatigue ; le test vérifie ce deuxième blocage.
         */
        @Test
        void tiredCharacterStopsActivityUntilItRests() {
            while (!hero.isTired()) {
                hero.eat(new Food(Character.MAX_LEVEL)); // garde la faim sous contrôle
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

        /**
         * Vérifie que le repos ne redonne de l'énergie que pendant le sommeil.
         * {@code rest()} renvoie faux si le personnage ne dort pas, et ne dépasse jamais le maximum.
         */
        @Test
        void restRestoresEnergyOnlyWhileSleeping() {
            hero.doActivity(false);
            assertFalse(hero.rest());
            hero.sleep();
            assertTrue(hero.rest());
            assertEquals(Character.MAX_LEVEL, hero.getTiredLevel());
        }

        /**
         * Vérifie qu'un personnage qui dort ne peut pas agir.
         * {@code canAct()} regarde aussi le sommeil ; le test vérifie ce troisième blocage.
         */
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

    /**
     * Tests des déplacements.
     */
    @Nested
    class Movement {
        /**
         * Vérifie qu'un nouveau personnage commence à la position (0, 0).
         * Les coordonnées sont des entiers qui valent 0 par défaut ; le test fixe ce point de départ.
         */
        @Test
        void startsAtOrigin() {
            assertEquals(0, hero.getX());
            assertEquals(0, hero.getY());
        }

        /**
         * Vérifie que le personnage se déplace d'un pas dans chacune des quatre directions.
         * Chaque direction de l'énumération {@code Direction} garde son propre pas (dx, dy),
         * ce qui évite un {@code switch} dans {@code move()}.
         */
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

        /**
         * Vérifie qu'un personnage qui dort ne se déplace pas.
         * {@code move()} passe aussi par {@code canAct()}.
         */
        @Test
        void cannotMoveWhileSleeping() {
            hero.sleep();
            assertFalse(hero.move(Direction.UP));
            assertEquals(0, hero.getY());
        }
    }

    /**
     * Tests des repas.
     */
    @Nested
    class Eating {
        /**
         * Vérifie que manger ajoute la valeur nutritive de la nourriture au niveau de faim.
         * Le personnage ne connaît pas les sortes de nourriture, il demande seulement sa valeur à l'objet {@code Food}.
         */
        @Test
        void addsNutritionalValue() {
            hero.doActivity(false);
            hero.doActivity(false); // faim = 90
            hero.eat(new Food(4));
            assertEquals(94, hero.getHungerLevel());
        }
    }

    /**
     * Tests de la magie de Noël.
     */
    @Nested
    class ChristmasMagic {
        /**
         * Vérifie que la magie totale commence à sa valeur de départ.
         * La magie totale commence à {@code INITIAL_TOTAL_MAGIC} et pas à 0, sinon la partie serait perdue tout de suite.
         */
        @Test
        void startsWithInitialTotal() {
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
            assertFalse(Character.isGameLost());
        }

        /**
         * Vérifie qu'augmenter ou baisser la magie d'un personnage change aussi la magie totale.
         * {@code setMagicIndicator()} ajoute la différence au total ; le total n'est donc jamais recalculé à la main.
         */
        @Test
        void increaseAndDecreaseUpdateIndicatorAndTotal() {
            hero.increaseMagic();
            assertEquals(1, hero.getMagicIndicator());
            assertEquals(Character.INITIAL_TOTAL_MAGIC + 1, Character.getTotalMagic());
            hero.decreaseMagic();
            assertEquals(0, hero.getMagicIndicator());
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
        }

        /**
         * Vérifie qu'une activité propre au personnage fait gagner de la magie.
         * {@code doActivity(true)} ajoute {@code OWN_ACTIVITY_MAGIC_GAIN} au total.
         */
        @Test
        void ownActivityGivesMagic() {
            hero.doActivity(true);
            assertEquals(Character.INITIAL_TOTAL_MAGIC + Character.OWN_ACTIVITY_MAGIC_GAIN,
                    Character.getTotalMagic());
        }

        /**
         * Vérifie qu'une autre activité ne fait pas gagner de magie.
         * Le booléen de {@code doActivity()} sépare les deux cas ; le test vérifie la branche sans gain.
         */
        @Test
        void otherActivityGivesNoMagic() {
            hero.doActivity(false);
            assertEquals(Character.INITIAL_TOTAL_MAGIC, Character.getTotalMagic());
        }

        /**
         * Vérifie que la magie d'un personnage qui compte double est ajoutée deux fois au total.
         * Le gain est multiplié par {@code getMagicMultiplier()}, qu'une sous-classe peut redéfinir.
         */
        @Test
        void magicCountsDoubleForCharactersWithMultiplierTwo() {
            Character child = new TestChild("Tim", Sex.MALE, 8);
            child.doActivity(true);
            assertEquals(Character.INITIAL_TOTAL_MAGIC + 2 * Character.OWN_ACTIVITY_MAGIC_GAIN,
                    Character.getTotalMagic());
        }

        /**
         * Vérifie que la partie est perdue quand la magie totale tombe à 0.
         * La défaite est calculée par {@code isGameLost()} avec la constante {@code LOSS_THRESHOLD}, au lieu d'être gardée dans un booléen.
         */
        @Test
        void gameIsLostWhenTotalReachesZero() {
            Character.setTotalMagic(0);
            assertTrue(Character.isGameLost());
        }

        /**
         * Vérifie que la magie totale ne descend jamais sous 0.
         * Chaque changement du total passe par {@code Math.max(0, ...)}.
         */
        @Test
        void totalNeverGoesBelowZero() {
            hero.setMagicIndicator(-50);
            assertEquals(0, Character.getTotalMagic());
            assertTrue(Character.isGameLost());
        }
    }
}
