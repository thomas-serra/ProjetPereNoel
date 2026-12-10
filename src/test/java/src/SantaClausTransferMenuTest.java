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

/**
 * Tests du choix « 5. Transfer a character » du menu du Père Noël.
 * Le menu reçoit son entrée ({@code Scanner}) et sa sortie ({@code PrintStream}) en paramètres :
 * les tests lui donnent des réponses écrites à l'avance et lisent ce qu'il affiche, sans clavier.
 */
class SantaClausTransferMenuTest {
    private ByteArrayOutputStream output;
    private Building workshop;
    private Building school;
    private Pixie pip;

    /**
     * Crée deux bâtiments, et place le lutin Pip dans le premier.
     */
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

    /**
     * Vérifie que le menu propose le transfert d'un personnage.
     * Le choix 5 a été ajouté au menu existant ; le test vérifie qu'il est bien affiché.
     */
    @Test
    void menuShowsTheTransferOption() {
        assertTrue(runMenu("0\n").contains("5. Transfer a character"));
    }

    /**
     * Vérifie qu'un transfert réussi déplace le personnage dans le bâtiment d'arrivée et le retire du bâtiment de départ.
     * {@code transferCharacter()} fait d'abord entrer le personnage à l'arrivée, puis le retire du départ ;
     * le test vérifie qu'il ne reste pas dans les deux bâtiments.
     */
    @Test
    void transferMovesTheCharacter() {
        String text = runMenu("5\n1\n1\n2\n0\n");
        assertTrue(text.contains("Pip has been transferred."));
        assertTrue(school.getLstCharacters().contains(pip));
        assertFalse(workshop.getLstCharacters().contains(pip));
    }

    /**
     * Vérifie qu'on ne peut pas choisir un personnage dans un bâtiment vide.
     * {@code selectCharacterFromMenu()} renvoie null avec un message, au lieu de lever une exception qui arrêterait le menu.
     */
    @Test
    void transferFromAnEmptyBuildingIsImpossible() {
        assertTrue(runMenu("5\n2\n0\n").contains("No characters inside."));
    }

    /**
     * Vérifie qu'un numéro de personnage qui n'existe pas est refusé, et que le personnage ne bouge pas.
     * Le numéro est vérifié avant de lire la liste, pour éviter une erreur d'index.
     */
    @Test
    void wrongCharacterNumberIsRefused() {
        assertTrue(runMenu("5\n1\n9\n0\n").contains("Invalid character number."));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }

    /**
     * Vérifie qu'une saisie qui n'est pas un nombre est refusée, et que le personnage ne bouge pas.
     * L'erreur de conversion est attrapée ({@code NumberFormatException}) et transformée en message.
     */
    @Test
    void characterChoiceMustBeANumber() {
        assertTrue(runMenu("5\n1\nx\n0\n").contains("Please enter a valid number."));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }

    /**
     * Vérifie qu'on ne peut pas transférer un personnage dans le bâtiment où il est déjà.
     * Sans ce refus, le personnage serait accueilli puis retiré du même bâtiment, et il disparaîtrait.
     */
    @Test
    void transferToTheSameBuildingIsRefused() {
        assertTrue(runMenu("5\n1\n1\n1\n0\n").contains("This character cannot be transferred"));
        assertTrue(workshop.getLstCharacters().contains(pip));
    }
}
