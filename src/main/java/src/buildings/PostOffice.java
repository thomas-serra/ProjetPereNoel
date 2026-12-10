package src.buildings;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.humanoids.PostmasterElf;
import java.util.Iterator;
import java.util.List;

/**
 * Bureau de poste : lieu de travail des elfes postiers, interdit aux créatures.
 */
public class PostOffice extends Building{

    /**
     * Crée un bureau de poste.
     *
     * @param surface la superficie du bureau de poste
     * @param capacity le nombre maximal de personnages
     */
    public PostOffice(float surface, int capacity) {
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
            throw new IllegalArgumentException("Creatures are not allowed to enter the post office");
        super.welcomeCharacter(c);
    }

    /**
     * Fait travailler un elfe postier, s'il est dans le bureau de poste.
     *
     * @param postmasterElf l'elfe qui travaille
     */
    public void toWork(PostmasterElf postmasterElf) {
        List<?> lst = super.getLstCharacters();
        Iterator<?> it = lst.iterator();
        for (;it.hasNext();) {
            if (it.next().equals(postmasterElf)) postmasterElf.toWork();
        }
    }

    /**
     * Fait travailler les elfes postiers présents dans le bureau de poste.
     */
    @Override
    public void performActivities() {
        super.performActivities();
        for (Character c : new java.util.ArrayList<>(getLstCharacters())) {
            if (c instanceof PostmasterElf elf) {
                toWork(elf);
            }
        }
    }
}
