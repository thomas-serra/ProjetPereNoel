package src.buildings;

import src.characters.Character;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tour de l'horloge : bâtiment unique qui ne peut accueillir aucun personnage.
 * Elle comptabilise la magie de Noël totale du village et donne l'heure.
 */
public class ClockTower extends Building{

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
}
