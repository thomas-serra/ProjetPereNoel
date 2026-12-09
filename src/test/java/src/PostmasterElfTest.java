package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.characters.Character.Sex;
import src.characters.actions.Work;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.PostmasterElf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostmasterElfTest {
    private PostmasterElf elf;

    @BeforeEach
    void setUp() {
        elf = new PostmasterElf("Felix", Sex.MALE, 480);
    }

    @Test
    void isAHumanoidWhoWorks() {
        assertTrue(elf instanceof Humanoids);
        assertTrue(elf instanceof Work);
    }

    @Test
    void workingRaisesMagic() {
        elf.toWork();
        assertEquals(1, elf.getMagicIndicator());
    }

    @Test
    void workingTwiceRaisesMagicTwice() {
        elf.toWork();
        elf.toWork();
        assertEquals(2, elf.getMagicIndicator());
    }
}
