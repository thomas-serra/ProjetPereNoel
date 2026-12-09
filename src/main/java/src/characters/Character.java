package src.characters;

import src.modules.Food;

public  class Character {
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

    public Character(String name, Sex sex, int age) {
        this.name = name;
        this.sex = sex;
        this.age = age;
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
    public void move() {
        // TODO: implement the actual movement (position, direction...)
        this.moving = true;
    }

    public void stop() {
        this.moving = false;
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
    /*    public void restore() {

    } */

    public void activity(boolean activity) {
        this.active = activity;
        if(activity) {
            totalMagic += 5;
        }
        // otherwise: resting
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
