package src.characters.creatures;

import src.characters.Character;

/**
 * Créature : renne, loup-garou, bonhomme de neige vivant ou esprit du Nord.
 * Les farces font baisser la magie des créatures, et les créatures peuvent dévorer des humanoïdes.
 * La classe est scellée : seules ces quatre sortes de créatures peuvent en hériter.
 */
public sealed class Creature extends Character permits LivingSnowman, NorthSpirit, Reindeer, Werewolf {

    /**
     * Crée une créature.
     *
     * @param name le nom de la créature
     * @param sex le sexe de la créature
     * @param age l'âge de la créature
     */
    public Creature(String name, Sex sex, int age) {
        super(name, sex, age);
    }
}
