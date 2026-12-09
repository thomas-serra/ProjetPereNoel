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
    private String name;
    private Sex sex;
    private int age;
    private boolean hungerIndicator;
    private boolean tiredIndicator;
    private int hungerLevel = 100;
    private int tiredLevel = 100;
    public static int totalMagic = 10;
    private int magicIndicator;
    private boolean moving;
    private boolean active;
    private Building currentBuilding;
    private final List<Event> receivedEvents = new ArrayList<>();
    private final List<Howl> heardHowls = new ArrayList<>();

    public Character(String name, Sex sex, int age) {
        this.name = name;
        this.sex = sex;
        this.age = age;
        HowlChannel.getInstance().register(this);
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public static int getTotalMagic() {
        return totalMagic;
    }

    public static void setTotalMagic(int totalMagic) {
        Character.totalMagic = totalMagic;
    }

    public void sound() {

    }
    /*
    public void moove() {
        int getNextKey() {
            try {
                synchronized (keys) {
                    while (keys.isEmpty()) {
                        keys.wait();
                    }
                    return keys.poll();
                }
            }
            catch (final InterruptedException e){
                return KeyEvent.VK_ESCAPE;
            }
        }
        int key = getNextKey();
       else if(key = VK_RIGHT) {
            player.setLocation(player.getX() + 1 ,player.getY());
            player.setRotation(0);
        }
        else if(key = VK_LEFT) {
            player.setLocation(player.getX() - 1 ,player.getY());
            player.setRotation(0);
        }
        else if(key = VK_UP) {
            player.setLocation(player.getX() ,player.getY() + 1);
            player.setRotation(0);
        }
        else(key = VK_DOWN) {
            player.setLocation(player.getX() ,player.getY() - 1);
            player.setRotation(0);
        }
    }

    public boolean isMoving() {
        return moving;
    }

    public boolean isActive() {
        return active;
    }

    public void setTiredIndicator(){
        if (moving || active){
            this.tiredLevel -= 5;
        }
    }
    public void setHungerIndicator(){
        if (moving || active){
            hungerLevel -= 5;
        }
    }
    */
    /*    public void restore() {

    } */

    public void activity(boolean activity) {
        this.active = activity;
        if(activity) {
            totalMagic += 5;
        }
        else {
            totalMagic = totalMagic;
            // resting
        }
    }

    public int getMagicIndicator() {
        return magicIndicator;
    }

    public void increaseMagicLevel() {
        setMagicIndicator(this.magicIndicator + 1);
    }

    public void decreaseMagicIndicator() {
        setMagicIndicator(this.magicIndicator - 1);
    }

    public void setMagicIndicator(int magic) {
        totalMagic -= this.magicIndicator;
        this.magicIndicator = magic;
        totalMagic += this.magicIndicator;
    }

    public void eat(Food food) {
        this.hungerLevel = food.getNutritiveValue();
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
        return "Character{" +
                "name='" + name + '\'' +
                ", sex=" + sex +
                ", age=" + age +
                ", hungerIndicator=" + hungerIndicator +
                ", tiredIndicator=" + tiredIndicator +
                ", hungerLevel=" + hungerLevel +
                ", magicIndicator=" + magicIndicator +
                '}';
    }

    public static enum Sex {
        MALE,
        FEMALE;
    }
}
