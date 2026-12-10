package src.characters.humanoids;

import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import src.characters.actions.Work;
import src.events.Prank;

import java.util.Random;

/**
 * Lutin : humanoïde qui travaille, se divertit et est un être fantastique.
 * Certains lutins deviennent temporairement farceurs et font des farces dans leur bâtiment.
 */
public final class Pixie extends Humanoids implements FantasticBeing, HaveFun, Work {

    /**
     * Générateur aléatoire utilisé pour choisir une farce au hasard.
     */
    private static final Random RANDOM = new Random();

    /**
     * Vrai tant que le lutin est farceur.
     */
    private boolean prankster = false;

    /**
     * Crée un lutin, qui n'est pas farceur.
     *
     * @param name le nom du lutin
     * @param sex le sexe du lutin
     * @param age l'âge du lutin
     */
    public Pixie(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    /**
     * Se divertit : le lutin arrête de travailler et sa magie augmente.
     */
    @Override
    public void toHaveFun() {
        setWorking(false);
        increaseMagicLevel();
    }

    /**
     * Travaille : le lutin est au travail et sa magie augmente.
     */
    @Override
    public void toWork() {
        setWorking(true);
        increaseMagicLevel();
    }

    /**
     * Se comporte en être fantastique : sa magie augmente.
     */
    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }

    /**
     * Transforme le lutin en lutin farceur, ou le fait redevenir un lutin normal.
     */
    public void transformation() {
        this.prankster = !prankster;
    }

    /**
     * Indique si le lutin est farceur.
     *
     * @return vrai s'il est farceur
     */
    public boolean isPrankster() {
        return prankster;
    }

    /**
     * Rend le lutin farceur ou non.
     *
     * @param prankster vrai pour le rendre farceur
     */
    public void setPrankster(boolean prankster) {
        this.prankster = prankster;
    }

    /**
     * Joue une farce d'une sorte donnée. Les farces sont illimitées et n'ont pas besoin d'être stockées.
     *
     * @param prankType la sorte de farce à jouer
     * @return l'événement {@link Prank} créé, ou {@code null} si le lutin n'est pas farceur
     * @throws IllegalArgumentException si la sorte de farce est null
     */
    public Prank makeAPrank(Prank.Type prankType) {
        if (!prankster) {
            return null;
        }
        if (prankType == null) {
            throw new IllegalArgumentException("Prank type cannot be null");
        }
        return playPrank(new Prank(prankType, this));
    }

    /**
     * Joue une farce donnée par son nom. Les farces sont illimitées et n'ont pas besoin d'être stockées.
     *
     * @param prankName le nom de la farce
     * @return l'événement {@link Prank} créé, ou {@code null} si le lutin n'est pas farceur
     */
    public Prank makeAPrank(String prankName) {
        if (!prankster) {
            return null;
        }
        return playPrank(new Prank(prankName, this));
    }

    /**
     * Joue une farce choisie au hasard parmi toutes les sortes de {@link Prank.Type}.
     * Les farces sont illimitées et n'ont pas besoin d'être stockées.
     *
     * @return l'événement {@link Prank} créé, ou {@code null} si le lutin n'est pas farceur
     */
    public Prank makeAPrank() {
        if (!prankster) {
            return null;
        }
        Prank.Type[] types = Prank.Type.values();
        return makeAPrank(types[RANDOM.nextInt(types.length)]);
    }

    /**
     * Joue une farce : le lutin arrête de travailler et la farce est annoncée à tout son bâtiment.
     *
     * @param prankEvent la farce à jouer
     * @return la même farce
     */
    private Prank playPrank(Prank prankEvent) {
        setWorking(false);
        System.out.println("The prankster pixie " + getName() + " played the following prank: " + prankEvent.getPrankName());
        if (getCurrentBuilding() != null) {
            getCurrentBuilding().announceEvent(prankEvent);
        }
        return prankEvent;
    }
}
