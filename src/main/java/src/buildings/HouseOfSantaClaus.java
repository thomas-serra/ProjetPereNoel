package src.buildings;

/**
 * Maison du Père Noël : bâtiment unique qui ne peut accueillir aucun personnage.
 */
public class HouseOfSantaClaus extends Building{

    /**
     * Crée la maison du Père Noël, avec une capacité de 0.
     *
     * @param surface la superficie de la maison
     */
    public HouseOfSantaClaus(float surface) {
        super(surface, 0); // Car personne n'est accueilli ici
    }

}
