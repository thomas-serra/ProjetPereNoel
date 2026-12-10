package src.buildings;

import src.characters.Character;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tour de l'horloge : bâtiment unique qui ne peut accueillir aucun personnage.
 * Elle comptabilise la magie de Noël totale du village et donne l'heure.
 * Elle peut sonner à intervalle régulier dans son propre thread, sans bloquer le reste de l'application.
 */
public class ClockTower extends Building{

    /**
     * Thread qui fait sonner la tour, ou null si elle ne sonne pas.
     */
    private Thread chimeThread;

    /**
     * Nombre de fois où la tour a sonné. Il est atomique, car le thread de la tour le modifie
     * pendant que les autres threads le lisent.
     */
    private final AtomicInteger chimes = new AtomicInteger();

    /**
     * Crée la tour de l'horloge, avec une capacité de 0.
     *
     * @param surface la superficie de la tour
     */
    public ClockTower(float surface) {
        super(surface, 0);
    }

    /**
     * Affiche l'heure actuelle dans la console.
     */
    public void giveTime() {
        SimpleDateFormat s = new SimpleDateFormat("HH:mm:ss");
        Date date = new Date();
        System.out.println(s.format(date));
    }

    /**
     * Affiche la magie de Noël totale du village dans la console.
     */
    public void showTotalMagic() {
        System.out.println(Character.getTotalMagic());
    }

    /**
     * Fait sonner la tour à intervalle régulier, dans un thread à part : à chaque sonnerie,
     * elle donne l'heure et la magie de Noël totale. Le thread est un démon, il ne retient donc
     * pas l'application quand elle se termine.
     *
     * @param periodMillis le temps entre deux sonneries, en millisecondes
     * @throws IllegalArgumentException si le temps n'est pas positif
     * @throws IllegalStateException si la tour sonne déjà
     */
    public synchronized void startChiming(long periodMillis) {
        if (periodMillis <= 0) {
            throw new IllegalArgumentException("The chime period must be positive");
        }
        if (isChiming()) {
            throw new IllegalStateException("The clock tower is already chiming");
        }
        chimeThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(periodMillis);
                    chimes.incrementAndGet();
                    giveTime();
                    showTotalMagic();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "clock-tower");
        chimeThread.setDaemon(true);
        chimeThread.start();
    }

    /**
     * Arrête de faire sonner la tour, et attend la fin de son thread. Ne fait rien si elle ne sonne pas.
     */
    public synchronized void stopChiming() {
        if (chimeThread == null) {
            return;
        }
        chimeThread.interrupt();
        try {
            chimeThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        chimeThread = null;
    }

    /**
     * Indique si la tour est en train de sonner.
     *
     * @return vrai si son thread tourne
     */
    public synchronized boolean isChiming() {
        return chimeThread != null && chimeThread.isAlive();
    }

    /**
     * Donne le nombre de fois où la tour a sonné.
     *
     * @return le nombre de sonneries
     */
    public int getChimes() {
        return chimes.get();
    }
}
