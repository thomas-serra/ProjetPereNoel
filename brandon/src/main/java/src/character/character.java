package src.character;

import src.modules.food;

public  class charcter {
    private String name;
    private char sex;
    private int age;
    private boolean hungerIndicator;
    private boolean tiredIndicator;
    private int hungerLevel = 100;
    private int tiredLevel = 100;
    public static int totalMagic = 10;
    private int magicIndicator;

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

    public char getSex() {
        return sex;
    }

    public void setSex(char sex) {
        this.sex = sex;
    }

    public static int getTotalMagic() {
        return totalMagic;
    }

    public static void setTotalMagic(int totalMagic) {
        charachter.totalMagic = totalMagic;
    }

    public void sound() {

    }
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
    public void setTiredIndicator(){
        if (moove || activity = true){
            this.tiredLevel -= 5;
        }
        else {
            this.tiredLevel = this.tiredLevel
        }
    }
    public void setHungerIndicator(){
        if (moove || activity = true){
            hungerLevel -= 5;
        }
        else {
            hungerLevel = hungerLevel
        }
    }
    /*    public void restaurer() {

    } */

    public void activity(boolean activity) {
        if(activity) {
            totalMagic += 5;
        }
        else {
            totalMagic = totalMagic
            //repos
        }
    }

    public int getMagicIndicator() {
        return magicIndicator;
    }

    public void increaseMagicLevel() {
        setMagicIndicator(this.magicIndicator + 1);
    }

    public void decreaseMagicIndicator() {
        setMagicIndicator(this.MagicIndicator - 1);
    }

    public void setIndicateurMagie(int magie) {
        magieTotale -= this.indicateurMagie;
        this.indicateurMagie = magie;
        magieTotale += this.indicateurMagie;
    }


    public void manger(Nourriture aliment) {

        this.niveauFaim = aliment.getValeurNutritive();
    }

    @Override
    public String toString() {
        return "Personnage{" +
                "nom='" + nom + '\'' +
                ", sexe=" + sexe +
                ", age=" + age +
                ", indicateurFaim=" + indicateurFaim +
                ", indicateurFatigue=" + indicateurFatigue +
                ", niveauFaim=" + niveauFaim +
                ", indicateurMagie=" + indicateurMagie +
                '}';
    }
}
