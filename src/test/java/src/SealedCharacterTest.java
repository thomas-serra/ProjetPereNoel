package src;

import org.junit.jupiter.api.Test;
import src.characters.creatures.Creature;
import src.characters.creatures.LivingSnowman;
import src.characters.creatures.NorthSpirit;
import src.characters.creatures.Reindeer;
import src.characters.creatures.Werewolf;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.Pixie;
import src.characters.humanoids.PostmasterElf;
import src.characters.humanoids.VisitingChild;

import java.lang.reflect.Modifier;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des types scellés : les humanoïdes et les créatures n'acceptent que les sortes de personnages du village.
 */
class SealedCharacterTest {

    /**
     * Vérifie que seuls les lutins, fées de Noël, elfes postiers et enfants visiteurs peuvent hériter de {@code Humanoids}.
     * La classe est scellée avec {@code permits} : le compilateur refuse toute autre sous-classe.
     */
    @Test
    void humanoidsOnlyPermitTheFourKindsOfHumanoids() {
        assertTrue(Humanoids.class.isSealed());
        assertEquals(Set.of(ChristmasFairy.class, Pixie.class, PostmasterElf.class, VisitingChild.class),
                Set.of(Humanoids.class.getPermittedSubclasses()));
    }

    /**
     * Vérifie que seuls les bonshommes de neige vivants, esprits du Nord, rennes et loups-garous peuvent hériter de {@code Creature}.
     * La classe est scellée avec {@code permits} : le compilateur refuse toute autre sous-classe.
     */
    @Test
    void creaturesOnlyPermitTheFourKindsOfCreatures() {
        assertTrue(Creature.class.isSealed());
        assertEquals(Set.of(LivingSnowman.class, NorthSpirit.class, Reindeer.class, Werewolf.class),
                Set.of(Creature.class.getPermittedSubclasses()));
    }

    /**
     * Vérifie que chaque sorte de personnage est finale.
     * Une sous-classe d'une classe scellée doit être {@code final}, {@code sealed} ou {@code non-sealed} ;
     * on a choisi {@code final}, car aucune sorte de personnage n'a de sous-sorte.
     */
    @Test
    void eachKindOfCharacterIsFinal() {
        for (Class<?> kind : Set.of(ChristmasFairy.class, Pixie.class, PostmasterElf.class, VisitingChild.class,
                LivingSnowman.class, NorthSpirit.class, Reindeer.class, Werewolf.class)) {
            assertTrue(Modifier.isFinal(kind.getModifiers()), kind.getSimpleName() + " should be final");
        }
    }
}
