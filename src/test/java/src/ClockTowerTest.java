package src;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import src.buildings.ClockTower;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la tour de l'horloge, qui sonne à intervalle régulier dans son propre thread.
 */
class ClockTowerTest {

    /**
     * Tour utilisée par chaque test, recréée avant chaque test.
     */
    private ClockTower tower;

    /**
     * Crée une nouvelle tour, qui ne sonne pas.
     */
    @BeforeEach
    void setUp() {
        tower = new ClockTower(60f);
    }

    /**
     * Arrête la tour après chaque test, pour qu'aucun thread ne continue pendant le test suivant.
     */
    @AfterEach
    void tearDown() {
        tower.stopChiming();
    }

    /**
     * Attend que la tour ait sonné un certain nombre de fois, deux secondes au plus.
     *
     * @param expectedChimes le nombre de sonneries attendu
     * @throws InterruptedException si l'attente est interrompue
     */
    private void waitForChimes(int expectedChimes) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2000;
        while (tower.getChimes() < expectedChimes && System.currentTimeMillis() < deadline) {
            Thread.sleep(5);
        }
    }

    /**
     * Vérifie qu'une tour qui vient d'être créée ne sonne pas.
     * Le thread n'est créé qu'au démarrage, pour ne pas tourner pour rien.
     */
    @Test
    void doesNotChimeAtFirst() {
        assertFalse(tower.isChiming());
        assertEquals(0, tower.getChimes());
    }

    /**
     * Vérifie que la tour sonne plusieurs fois une fois démarrée.
     * Le thread boucle et attend entre deux sonneries ; le test attend au lieu de supposer une durée exacte,
     * car l'ordonnanceur ne garantit pas le moment précis.
     *
     * @throws InterruptedException si l'attente est interrompue
     */
    @Test
    void chimesRegularlyOnceStarted() throws InterruptedException {
        tower.startChiming(10);
        assertTrue(tower.isChiming());
        waitForChimes(3);
        assertTrue(tower.getChimes() >= 3);
    }

    /**
     * Vérifie qu'une tour arrêtée ne sonne plus et que son thread est terminé.
     * {@code stopChiming()} interrompt le thread puis attend sa fin avec {@code join()},
     * pour qu'il ne reste aucun thread en arrière-plan.
     *
     * @throws InterruptedException si l'attente est interrompue
     */
    @Test
    void stopsChimingWhenStopped() throws InterruptedException {
        tower.startChiming(10);
        waitForChimes(1);
        tower.stopChiming();
        int chimesAfterStop = tower.getChimes();
        Thread.sleep(50);
        assertFalse(tower.isChiming());
        assertEquals(chimesAfterStop, tower.getChimes());
    }

    /**
     * Vérifie qu'on ne peut pas démarrer une tour qui sonne déjà.
     * Sinon deux threads la feraient sonner en même temps et compteraient deux fois chaque intervalle.
     */
    @Test
    void cannotStartTwice() {
        tower.startChiming(1000);
        assertThrows(IllegalStateException.class, () -> tower.startChiming(1000));
    }

    /**
     * Vérifie qu'un temps entre deux sonneries nul ou négatif est refusé.
     * Le temps est vérifié avant de créer le thread, pour ne jamais lancer un thread qui boucle sans attendre.
     */
    @Test
    void refusesNonPositivePeriod() {
        assertThrows(IllegalArgumentException.class, () -> tower.startChiming(0));
        assertThrows(IllegalArgumentException.class, () -> tower.startChiming(-5));
        assertFalse(tower.isChiming());
    }

    /**
     * Vérifie qu'arrêter une tour qui ne sonne pas ne provoque pas d'erreur.
     * {@code stopChiming()} ne fait rien s'il n'y a pas de thread, pour pouvoir l'appeler sans précaution.
     */
    @Test
    void stoppingWithoutStartingDoesNothing() {
        tower.stopChiming();
        assertFalse(tower.isChiming());
    }
}
