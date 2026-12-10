package src.characters;

import src.Observable;
import src.Observer;
import src.buildings.Building;
import src.events.Event;
import src.events.Howl;
import src.events.HowlChannel;
import src.modules.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Character implements Observer<Event> {
    public static final int MAX_LEVEL = 100;
    public static final int HUNGER_THRESHOLD = 20;   // hungerLevel <= threshold -> must eat
    public static final int TIRED_THRESHOLD = 20;    // tiredLevel <= threshold -> must rest
    public static final int ACTION_COST = 5;
    public static final int REST_RECOVERY = 20;
    public static final int OWN_ACTIVITY_MAGIC_GAIN = 5;
    public static final int INITIAL_TOTAL_MAGIC = 10;
    public static final int LOSS_THRESHOLD = 0;      // totalMagic <= threshold -> game lost

    private String name;
    private Sex sex;
    private int age;
    private boolean hungerIndicator;
    private boolean tiredIndicator;
    private int hungerLevel = MAX_LEVEL;
    private int tiredLevel = MAX_LEVEL;
    public static int totalMagic = INITIAL_TOTAL_MAGIC;
    private int magicIndicator;
    private boolean moving;
    private boolean active;
    private boolean sleeping;
    private int x;
    private int y;
    private Building currentBuilding;
    private final List<Event> receivedEvents = new ArrayList<>();
    private final List<Howl> heardHowls = new ArrayList<>();

    public enum Direction {
        UP(0, 1), DOWN(0, -1), LEFT(-1, 0), RIGHT(1, 0);

        private final int dx;
        private final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    public Character(String name, Sex sex, int age) {
        setName(name);
        setSex(sex);
        setAge(age);
        HowlChannel.getInstance().register(this);
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("age must be positive");
        }
        this.age = age;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        if (sex == null) {
            throw new IllegalArgumentException("sex must not be null");
        }
        this.sex = sex;
    }

    public static int getTotalMagic() {
        return totalMagic;
    }

    public static void setTotalMagic(int value) {
        totalMagic = Math.max(0, value);
    }

    public static void resetTotalMagic() {
        totalMagic = INITIAL_TOTAL_MAGIC;
    }

    public static boolean isGameLost() {
        return totalMagic <= LOSS_THRESHOLD;
    }

    public String sound() {
        return name + " makes a sound";
    }

    public int getHungerLevel() {
        return hungerLevel;
    }

    public int getTiredLevel() {
        return tiredLevel;
    }

    public void setHungerLevel(int hungerLevel) {
        if (hungerLevel < 0 || hungerLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("Hunger level must be between 0 and " + MAX_LEVEL);
        }
        this.hungerLevel = hungerLevel;
    }

    public void setTiredLevel(int tiredLevel) {
        if (tiredLevel < 0 || tiredLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("Tired level must be between 0 and " + MAX_LEVEL);
        }
        this.tiredLevel = tiredLevel;
    }

    public void decreaseHungerLevel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        setHungerLevel(Math.max(0, hungerLevel - amount));
    }

    public void decreaseTiredLevel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        setTiredLevel(Math.max(0, tiredLevel - amount));
    }

    public boolean isHungry() {
        return hungerLevel <= HUNGER_THRESHOLD;
    }

    public boolean isTired() {
        return tiredLevel <= TIRED_THRESHOLD;
    }

    public boolean isSleeping() {
        return sleeping;
    }

    public void sleep() {
        this.sleeping = true;
    }

    public void wakeUp() {
        this.sleeping = false;
    }

    public boolean rest() {
        if (!sleeping) {
            return false;
        }
        tiredLevel = Math.min(MAX_LEVEL, tiredLevel + REST_RECOVERY);
        return true;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean move(Direction direction) {
        if (direction == null) {
            throw new IllegalArgumentException("direction must not be null");
        }
        if (!canAct()) {
            return false;
        }
        x += direction.dx;
        y += direction.dy;
        spendEnergy();
        return true;
    }

    public boolean canAct() {
        return !sleeping && !isHungry() && !isTired();
    }

    public boolean doActivity(boolean ownActivity) {
        if (!canAct()) {
            return false;
        }
        spendEnergy();
        if (ownActivity) {
            changeTotalMagic(OWN_ACTIVITY_MAGIC_GAIN * getMagicMultiplier());
        }
        return true;
    }

    public void activity(boolean activity) {
        this.active = activity;
        if (activity) {
            changeTotalMagic(OWN_ACTIVITY_MAGIC_GAIN * getMagicMultiplier());
        }
    }

    protected int getMagicMultiplier() {
        return 1;
    }

    public int getMagicIndicator() {
        return magicIndicator;
    }

    public void increaseMagic() {
        setMagicIndicator(magicIndicator + 1);
    }

    public void decreaseMagic() {
        setMagicIndicator(magicIndicator - 1);
    }

    public void increaseMagicLevel() {
        setMagicIndicator(this.magicIndicator + 1);
    }

    public void decreaseMagicIndicator() {
        setMagicIndicator(this.magicIndicator - 1);
    }

    public void setMagicIndicator(int magic) {
        changeTotalMagic((magic - this.magicIndicator) * getMagicMultiplier());
        this.magicIndicator = magic;
    }

    private static void changeTotalMagic(int delta) {
        totalMagic = Math.max(0, totalMagic + delta);
    }

    private void spendEnergy() {
        hungerLevel = Math.max(0, hungerLevel - ACTION_COST);
        tiredLevel = Math.max(0, tiredLevel - ACTION_COST);
    }

    public boolean eat(Food food) {
        if (food == null) {
            throw new IllegalArgumentException("food must not be null");
        }
        if (sleeping) {
            return false;
        }
        hungerLevel = Math.min(MAX_LEVEL, hungerLevel + food.getNutritiveValue());
        return true;
    }

    public void enterBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.welcomeCharacter(this);
    }

    public void leaveBuilding() {
        if (currentBuilding == null) {
            throw new IllegalStateException("This character is not in any building");
        }
        currentBuilding.removeCharacter(this);
    }

    public Building getCurrentBuilding() {
        return currentBuilding;
    }

    public void setCurrentBuilding(Building currentBuilding) {
        this.currentBuilding = currentBuilding;
    }

    @Override
    public void update(Observable<Event> source, Event event) {
        if (event != null) {
            receivedEvents.add(event);
            System.out.println(name + " has been informed by " + source.getClass().getSimpleName() + ": " + event);
            event.onPerceivedBy(this);
        }
    }

    public List<Event> getReceivedEvents() {
        return Collections.unmodifiableList(receivedEvents);
    }

    public Event getLastReceivedEvent() {
        return receivedEvents.isEmpty() ? null : receivedEvents.get(receivedEvents.size() - 1);
    }

    public void onHowlHeard(Howl howl) {
        if (howl != null) {
            heardHowls.add(howl);
            howl.onPerceivedBy(this);
        }
    }

    public List<Howl> getHeardHowls() {
        return Collections.unmodifiableList(heardHowls);
    }

    public Howl getLastHeardHowl() {
        return heardHowls.isEmpty() ? null : heardHowls.get(heardHowls.size() - 1);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "name='" + name + '\'' +
                ", sex=" + sex +
                ", age=" + age +
                ", hungerIndicator=" + hungerIndicator +
                ", tiredIndicator=" + tiredIndicator +
                ", hungerLevel=" + hungerLevel +
                ", tiredLevel=" + tiredLevel +
                ", magicIndicator=" + magicIndicator +
                ", sleeping=" + sleeping +
                ", position=(" + x + "," + y + ")" +
                '}';
    }

    public static enum Sex {
        MALE,
        FEMALE;
    }
}
