package src.characters.humanoids;

import src.characters.actions.FantasticBeing;
import src.characters.actions.HaveFun;
import src.characters.actions.Work;
import src.events.Prank;

import java.util.Random;

public final class Pixie extends Humanoids implements FantasticBeing, HaveFun, Work {
    private static final Random RANDOM = new Random();
    private boolean prankster = false;

    public Pixie(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public void toHaveFun() {
        setWorking(false);
        increaseMagicLevel();
    }

    @Override
    public void toWork() {
        setWorking(true);
        increaseMagicLevel();
    }

    @Override
    public void doFantasticThings() {
        increaseMagicLevel();
    }

    public void transformation() {
        this.prankster = !prankster;
    }

    public boolean isPrankster() {
        return prankster;
    }

    public void setPrankster(boolean prankster) {
        this.prankster = prankster;
    }

    /**
     * Plays a specific prank type. Pranks are unlimited and do not need to be stored.
     *
     * @param prankType the type of prank to play
     * @return the {@link Prank} event created, or {@code null} if this pixie is not a prankster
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
     * Plays a custom prank by name. Pranks are unlimited and do not need to be stored.
     *
     * @param prankName description/name of the prank
     * @return the {@link Prank} event created, or {@code null} if this pixie is not a prankster
     */
    public Prank makeAPrank(String prankName) {
        if (!prankster) {
            return null;
        }
        return playPrank(new Prank(prankName, this));
    }

    /**
     * Plays a random prank among all available {@link Prank.Type}s.
     * Pranks are unlimited and do not need to be stored.
     *
     * @return the {@link Prank} event created, or {@code null} if this pixie is not a prankster
     */
    public Prank makeAPrank() {
        if (!prankster) {
            return null;
        }
        Prank.Type[] types = Prank.Type.values();
        return makeAPrank(types[RANDOM.nextInt(types.length)]);
    }

    private Prank playPrank(Prank prankEvent) {
        setWorking(false);
        System.out.println("The prankster pixie " + getName() + " played the following prank: " + prankEvent.getPrankName());
        if (getCurrentBuilding() != null) {
            getCurrentBuilding().announceEvent(prankEvent);
        }
        return prankEvent;
    }
}