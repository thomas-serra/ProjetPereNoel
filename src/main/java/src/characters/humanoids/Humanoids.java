package src.characters.humanoids;

import src.characters.Character;

/**
 * Humanoïde : lutin, elfe postier, fée de Noël ou enfant visiteur.
 * Un humanoïde peut être au travail, ce qui change la façon dont il perçoit les farces.
 * La classe est scellée : seules ces quatre sortes d'humanoïdes peuvent en hériter.
 */
public sealed class Humanoids extends Character permits ChristmasFairy, Pixie, PostmasterElf, VisitingChild {

    /**
     * Vrai tant que l'humanoïde est vivant.
     */
    private boolean alive = true;

    /**
     * Vrai tant que l'humanoïde est au travail.
     */
    private boolean working = false;

    /**
     * Crée un humanoïde.
     *
     * @param name le nom de l'humanoïde
     * @param sex le sexe de l'humanoïde
     * @param age l'âge de l'humanoïde
     */
    public Humanoids(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Indique si l'humanoïde est vivant.
     *
     * @return vrai s'il est vivant
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Indique si l'humanoïde est au travail.
     *
     * @return vrai s'il est au travail
     */
    public boolean isWorking() {
        return working;
    }

    /**
     * Met l'humanoïde au travail, ou arrête son travail.
     *
     * @param working vrai pour le mettre au travail
     */
    public void setWorking(boolean working) {
        this.working = working;
    }

    /**
     * Arrête le travail de l'humanoïde.
     */
    public void stopWorking() {
        this.working = false;
    }

    /**
     * Commence une activité ou se repose. Se reposer arrête aussi le travail.
     *
     * @param activity vrai pour une activité, faux pour se reposer
     */
    @Override
    public void activity(boolean activity) {
        super.activity(activity);
        if (!activity) {
            this.working = false;
        }
    }
}
