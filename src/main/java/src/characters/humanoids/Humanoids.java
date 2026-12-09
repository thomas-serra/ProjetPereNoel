package src.characters.humanoids;

import src.characters.Character;

public class Humanoids extends Character {
    private boolean alive = true;
    private boolean working = false;

    public Humanoids(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    public boolean isAlive() {
        return alive;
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
