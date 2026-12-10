package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.Building;
import src.characters.Character.Sex;
import src.characters.humanoids.Pixie;
import src.village.SantaClaus;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SantaClausTransferMenuTest {
    private ByteArrayOutputStream output;
    private Building workshop;
    private Building school;
    private Pixie pip;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        workshop = new Building(100, 5);
        workshop.setName("A - Workshop");
        school = new Building(100, 5);
        school.setName("B - School");
        pip = new Pixie("Pip", Sex.MALE, 312);
        workshop.welcomeCharacter(pip);
    }

    private String runMenu(String input) {
        SantaClaus.getInstance().openMenu(List.of(workshop, school), new Scanner(input), new PrintStream(output));
        return output.toString();
    }

    @Test
    void menuShowsTheTransferOption() {
        assertTrue(runMenu("0\n").contains("5. Transfer a character"));
    }

    @Test
    void transferMovesTheCharacter() {
        String text = runMenu("5\n1\n1\n2\n0\n");
        assertTrue(text.contains("Pip has been transferred."));
        assertTrue(school.getLstCharacters().contains(pip));
        assertFalse(workshop.getLstCharacters().contains(pip));
    }

    @Test
    void transferFromAnEmptyBuildingIsImpossible() {
        assertTrue(runMenu("5\n2\n0\n").contains("No characters inside."));
    }

    @Test
    void wrongCharacterNumberIsRefused() {
        assertTrue(runMenu("5\n1\n9\n0\n").contains("Invalid character number."));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }

    @Test
    void characterChoiceMustBeANumber() {
        assertTrue(runMenu("5\n1\nx\n0\n").contains("Please enter a valid number."));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }

    @Test
    void transferToTheSameBuildingIsRefused() {
        assertTrue(runMenu("5\n1\n1\n1\n0\n").contains("This character cannot be transferred"));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }
}
