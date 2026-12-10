package src.buildings;

import src.characters.Character;
import src.characters.actions.Work;
import src.characters.humanoids.ChristmasFairy;
import src.characters.humanoids.Pixie;
import src.characters.creatures.Creature;
import java.util.Iterator;
import java.util.List;

/**
 * Atelier de fabrication : lieu de travail des lutins et des fées de Noël, interdit aux créatures.
 */
public class Workshop extends Building {

    /**
     * Crée un atelier de fabrication.
     *
     * @param surface la superficie de l'atelier
     * @param capacity le nombre maximal de personnages
     */
    public Workshop(float surface, int capacity) {
        super(surface, capacity);
    }

    /**
     * Accueille un personnage, sauf si c'est une créature.
     *
     * @param c le personnage à accueillir
     * @throws IllegalArgumentException si le personnage est une créature ou ne peut pas être accueilli
     */
    @Override
    public void welcomeCharacter(Character c) {
        if (c instanceof Creature)
            throw new IllegalArgumentException("Creatures are not allowed to enter the workshop");
        super.welcomeCharacter(c);
    }

    /**
     * Fait travailler un lutin ou une fée de Noël, s'il est dans l'atelier.
     *
     * @param c le personnage qui travaille
     * @throws IllegalArgumentException si le personnage n'est ni un lutin ni une fée de Noël
     */
    public void toWork(Character c) {
        if (c instanceof Pixie || c instanceof ChristmasFairy) {
            List<?> lst = super.getLstCharacters();
            Iterator<?> it = lst.iterator();
            for (;it.hasNext();) {
                if (it.next().equals(c)) ((Work) c).toWork();
            }
        }
        else
            throw new IllegalArgumentException("Only pixies and Christmas fairies can work in the workshop");
    }

    /**
     * Fait travailler les lutins et les fées de Noël présents dans l'atelier.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            if (c instanceof Pixie || c instanceof ChristmasFairy) {
                toWork(c);
            }
        }
    }
}
