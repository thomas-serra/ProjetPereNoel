package src.character;
 
import src.modules.food;
 
public abstract class character {
 
    public static final int MAX_LEVEL = 100;
    public static final int HUNGER_THRESHOLD = 20;   // hungerLevel <= threshold -> must eat
    public static final int TIRED_THRESHOLD = 20;    // tiredLevel <= threshold -> must rest
    public static final int ACTION_COST = 5;
    public static final int REST_RECOVERY = 20;
    public static final int OWN_ACTIVITY_MAGIC_GAIN = 5;
    public static final int INITIAL_TOTAL_MAGIC = 10;
    public static final int LOSS_THRESHOLD = 0;      // totalMagic <= threshold -> game lost
 
    private static int totalMagic = INITIAL_TOTAL_MAGIC;
    private String name;
    private char sex;
    private int age;
 
    /** 100 = fully fed, 0 = starving. */
    private int hungerLevel = MAX_LEVEL;
    /** 100 = fully rested, 0 = exhausted. */
    private int tiredLevel = MAX_LEVEL;
    private int magicIndicator;
    private boolean sleeping;
    private int x;
    private int y;
 
    public enum Direction {
        UP(0, 1), DOWN(0, -1), LEFT(-1, 0), RIGHT(1, 0);
 
        private final int dx;
        private final int dy;
 
        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }
 
    protected character(String name, char sex, int age) {
        setName(name);
        setSex(sex);
        setAge(age);
    }
 
// Identity 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty");
        }
        this.name = name;
    }
 
    public char getSex() {
        return sex;
    }
 
    public void setSex(char sex) {
        if (sex != 'M' && sex != 'F') {
            throw new IllegalArgumentException("sex must be 'M' or 'F'");
        }
        this.sex = sex;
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
 
    //sound
 
    /** Each kind of character (and each lycanthrope rank) defines its own sound. */
    public abstract String sound();
 
    //hunger/tiredness indicators
 
    public int getHungerLevel() {
        return hungerLevel;
    }
 
    public int getTiredLevel() {
        return tiredLevel;
    }
 
    /** True when hunger is too high: the character stops its activity and must eat. */
    public boolean isHungry() {
        return hungerLevel <= HUNGER_THRESHOLD;
    }
 
    /** True when tiredness is too high: the character stops its activity and must rest. */
    public boolean isTired() {
        return tiredLevel <= TIRED_THRESHOLD;
    }
 
    //resting state
 
    public boolean isSleeping() {
        return sleeping;
    }
 
    public void sleep() {
        this.sleeping = true;
    }
 
    public void wakeUp() {
        this.sleeping = false;
    }
 
    /** Recovers energy. Returns false if the character is not sleeping. */
    public boolean rest() {
        if (!sleeping) {
            return false;
        }
        tiredLevel = Math.min(MAX_LEVEL, tiredLevel + REST_RECOVERY);
        return true;
    }
 
    //move
 
    public int getX() {
        return x;
    }
 
    public int getY() {
        return y;
    }
 
    // Returns false (and does nothing) if the character cannot act: asleep, hungry or tired.
    public boolean move(Direction direction) {
        if (!canAct()) {
            return false;
        }
        x += direction.dx;
        y += direction.dy;
        spendEnergy();
        return true;
    }
 
    //eat
 
    // Eating is only possible when not sleeping. Returns false otherwise. 
    public boolean eat(food aliment) {
        if (sleeping) {
            return false;
        }
        hungerLevel = Math.min(MAX_LEVEL, hungerLevel + aliment.getNutritionalValue());
        return true;
    }
 
    //activity
 
    /*
     * Performs an activity. If it is one of the character's own activities, the
     * Christmas magic increases. Returns false (activity stopped) if the character
     * is asleep, hungry or tired.
     */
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
 
    // True if the character is able to move or do an activity right now.
    public boolean canAct() {
        return !sleeping && !isHungry() && !isTired();
    }
 
    //Christmas magic
 
    // Visiting children override this to 2: their Christmas magic counts double.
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
 
    public void setMagicIndicator(int magic) {
        changeTotalMagic((magic - this.magicIndicator) * getMagicMultiplier());
        this.magicIndicator = magic;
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
 
    // The game is lost when the total Christmas magic reaches 0.
    public static boolean isGameLost() {
        return totalMagic <= LOSS_THRESHOLD;
    }
 
    //internals
 
    private static void changeTotalMagic(int delta) {
        totalMagic = Math.max(0, totalMagic + delta);
    }
 
    private void spendEnergy() {
        hungerLevel = Math.max(0, hungerLevel - ACTION_COST);
        tiredLevel = Math.max(0, tiredLevel - ACTION_COST);
    }
 
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{name='" + name + "', sex=" + sex + ", age=" + age
                + ", hungerLevel=" + hungerLevel + ", tiredLevel=" + tiredLevel
                + ", magicIndicator=" + magicIndicator + ", sleeping=" + sleeping
                + ", position=(" + x + "," + y + ")}";
    }
}
 
