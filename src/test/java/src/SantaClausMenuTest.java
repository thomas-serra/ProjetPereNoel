package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.characters.Character.Sex;
import src.characters.humanoids.Pixie;
import src.village.SantaClausMenu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SantaClausMenuTest {
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Building first;
    private Building second;
    private Pixie pip;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        first = new Building(100, 5);
        second = new Building(100, 5);
        pip = new Pixie("Pip", Sex.MALE, 312);
        first.welcomeCharacter(pip);
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private void runMenu(String input) {
        new SantaClausMenu(List.of(first, second), new Scanner(input)).run();
    }

    @Test
    void inspectingShowsTheCharactersInside() {
        runMenu("1\n1\n0\n");
        assertTrue(output.toString().contains("Pip"));
    }

    @Test
    void transferMovesTheCharacter() {
        runMenu("3\n1\n1\n2\n0\n");
        assertTrue(second.getLstCharacters().contains(pip));
        assertFalse(first.getLstCharacters().contains(pip));
    }

    @Test
    void maintenanceOfACleanBuildingShowsWhyItIsImpossible() {
        runMenu("2\n1\n0\n");
        assertTrue(output.toString().contains("already clean"));
    }

    @Test
    void transferFromAnEmptyBuildingShowsWhyItIsImpossible() {
        runMenu("3\n2\n0\n");
        assertTrue(output.toString().contains("There is nobody in this building"));
    }

    @Test
    void invalidInputIsAskedAgain() {
        runMenu("abc\n9\n0\n");
        assertTrue(output.toString().contains("abc is not a number"));
        assertTrue(output.toString().contains("Choose a number between 0 and 3"));
    }

    @Test
    void withoutBuildingNothingCanBeChosen() {
        new SantaClausMenu(List.of(), new Scanner("1\n0\n")).run();
        assertTrue(output.toString().contains("There is no building"));
    }

    @Test
    void endOfInputQuitsTheMenu() {
        runMenu("");
        assertTrue(first.getLstCharacters().contains(pip));
    }
}
