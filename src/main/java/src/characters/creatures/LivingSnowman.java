package src.characters.creatures;

import src.characters.actions.FantasticBeing;

/**
 * Bonhomme de neige vivant : créature qui est un être fantastique.
 * Il ne reste pas vivant s'il reste trop longtemps en intérieur : après plus de 3 tours de suite à l'intérieur, il fond.
 */
public final class LivingSnowman extends Creature implements FantasticBeing {

    /**
     * Nombre de tours de suite qu'il peut passer à l'intérieur sans fondre.
     */
    private static final int MAX_TURNS_INSIDE = 3;

    /**
     * Nombre de tours de suite passés à l'intérieur.
     */
    private int counter;

    /**
     * Vrai une fois que le bonhomme de neige a fondu.
     */
    private boolean isMelted = false;

    /**
     * Crée un bonhomme de neige vivant.
     *
     * @param name le nom du bonhomme de neige
     * @param sex le sexe du bonhomme de neige
     * @param age l'âge du bonhomme de neige
     */
    public LivingSnowman(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Se comporte en être fantastique : sa magie augmente.
     */
    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }

    /**
     * Fait fondre le bonhomme de neige.
     */
    public void toMelt(){
        this.isMelted = true;
    }

    /**
     * Passe un tour : à l'intérieur, le compteur augmente ; dehors, il revient à 0.
     * Après plus de 3 tours de suite à l'intérieur, le bonhomme de neige fond.
     *
     * @param inside vrai si le bonhomme de neige passe le tour à l'intérieur
     */
    public void spendTurn(boolean inside) {
        if (inside) {
            counter++;
        } else {
            counter = 0;
        }
        if (counter > MAX_TURNS_INSIDE) {
            toMelt();
        }
    }

    /**
     * Indique si le bonhomme de neige a fondu.
     *
     * @return vrai s'il a fondu
     */
    public boolean isMelted() {
        return isMelted;
    }
}
