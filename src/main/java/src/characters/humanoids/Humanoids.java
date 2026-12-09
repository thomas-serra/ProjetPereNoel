package src.characters.humanoids;

import src.characters.Character;
import src.characters.creatures.Creature;

public class Humanoids extends Character {
    private boolean alive = true;
    private boolean working = false;
    private Creature devouredBy;

    public Humanoids(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isDevoured() {
        return devouredBy != null;
    }

    public Creature getDevouredBy() {
        return devouredBy;
    }

    public void beDevouredBy(Creature predator) {
        if (predator == null) {
            throw new IllegalArgumentException("Predator creature cannot be null");
        }
        if (!this.alive) {
            throw new IllegalStateException(getName() + " is already dead");
        }
        this.alive = false;
        this.working = false;
        this.devouredBy = predator;
        wakeUp();
        if (getCurrentBuilding() != null) {
            leaveBuilding();
        }
    }

    public boolean isWorking() {
        return working;
    }

    public void setWorking(boolean working) {
        this.working = working;
    }

    public void stopWorking() {
        this.working = false;
    }

    @Override
    public void activity(boolean activity) {
        super.activity(activity);
        if (!activity) {
            this.working = false;
        }
    }
}
