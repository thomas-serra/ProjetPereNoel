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

/**
 * Personnage du village, humanoïde ou créature.
 * Chaque personnage a un nom, un sexe, un âge, un niveau de faim, un niveau de fatigue et un indicateur de magie de Noël.
 * Il peut émettre un son, se déplacer, se restaurer (quand il ne dort pas), se reposer ou exercer une activité,
 * et augmenter ou baisser sa magie de Noël. La magie de tous les personnages s'additionne dans un total :
 * quand ce total tombe à 0, la partie est perdue.
 * Un personnage écoute les événements de son bâtiment et les hurlements des loups-garous.
 */
public class Character implements Observer<Event> {

    /**
     * Niveau maximal de faim et de fatigue : 100 veut dire rassasié ou complètement reposé.
     */
    public static final int MAX_LEVEL = 100;

    /**
     * À ce niveau de faim ou en dessous, le personnage doit manger avant d'agir.
     */
    public static final int HUNGER_THRESHOLD = 20;   // hungerLevel <= seuil -> doit manger

    /**
     * À ce niveau de fatigue ou en dessous, le personnage doit se reposer avant d'agir.
     */
    public static final int TIRED_THRESHOLD = 20;    // tiredLevel <= seuil -> doit se reposer

    /**
     * Faim et fatigue perdues à chaque déplacement ou activité.
     */
    public static final int ACTION_COST = 5;

    /**
     * Fatigue récupérée à chaque repos.
     */
    public static final int REST_RECOVERY = 20;

    /**
     * Magie ajoutée au total par chaque activité propre au personnage.
     */
    public static final int OWN_ACTIVITY_MAGIC_GAIN = 5;

    /**
     * Magie de Noël totale au début de la partie.
     */
    public static final int INITIAL_TOTAL_MAGIC = 10;

    /**
     * À cette magie totale ou en dessous, la partie est perdue.
     */
    public static final int LOSS_THRESHOLD = 0;      // totalMagic <= seuil -> partie perdue

    /**
     * À cette magie totale ou au-dessus, la partie est gagnée : le Père Noël lance sa tournée.
     */
    public static final int WIN_THRESHOLD = 30;

    /**
     * Nom du personnage.
     */
    private String name;

    /**
     * Sexe du personnage.
     */
    private Sex sex;

    /**
     * Âge du personnage.
     */
    private int age;

    /**
     * Indicateur de faim affiché dans la description.
     */
    private boolean hungerIndicator;

    /**
     * Indicateur de fatigue affiché dans la description.
     */
    private boolean tiredIndicator;

    /**
     * Niveau de faim : 100 veut dire rassasié, 0 affamé.
     */
    private int hungerLevel = MAX_LEVEL;

    /**
     * Niveau de fatigue : 100 veut dire complètement reposé, 0 épuisé.
     */
    private int tiredLevel = MAX_LEVEL;

    /**
     * Magie de Noël totale du village, partagée par tous les personnages.
     */
    public static int totalMagic = INITIAL_TOTAL_MAGIC;

    /**
     * Magie de Noël de ce personnage.
     */
    private int magicIndicator;

    /**
     * Vrai pendant que le personnage se déplace.
     */
    private boolean moving;

    /**
     * Vrai pendant que le personnage exerce une activité.
     */
    private boolean active;

    /**
     * Vrai pendant que le personnage dort.
     */
    private boolean sleeping;

    /**
     * Position horizontale du personnage.
     */
    private int x;

    /**
     * Position verticale du personnage.
     */
    private int y;

    /**
     * Bâtiment où se trouve le personnage, ou null.
     */
    private Building currentBuilding;

    /**
     * Événements reçus des bâtiments.
     */
    private final List<Event> receivedEvents = new ArrayList<>();

    /**
     * Hurlements entendus.
     */
    private final List<Howl> heardHowls = new ArrayList<>();

    /**
     * Les quatre directions dans lesquelles un personnage peut se déplacer : UP (haut), DOWN (bas),
     * LEFT (gauche) et RIGHT (droite).
     */
    public enum Direction {
        UP(0, 1), DOWN(0, -1), LEFT(-1, 0), RIGHT(1, 0);

        /**
         * Pas horizontal.
         */
        private final int dx;

        /**
         * Pas vertical.
         */
        private final int dy;

        /**
         * Crée une direction.
         *
         * @param dx le pas horizontal
         * @param dy le pas vertical
         */
        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    /**
     * Crée un personnage rassasié et reposé, qui écoute les hurlements.
     *
     * @param name le nom du personnage
     * @param sex le sexe du personnage
     * @param age l'âge du personnage
     * @throws IllegalArgumentException si le nom est vide, le sexe null ou l'âge négatif
     */
    public Character(String name, Sex sex, int age) {
        setName(name);
        setSex(sex);
        setAge(age);
        HowlChannel.getInstance().register(this);
    }

    /**
     * Change le nom du personnage.
     *
     * @param name le nouveau nom
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty");
        }
        this.name = name;
    }

    /**
     * Donne le nom du personnage.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Donne l'âge du personnage.
     *
     * @return l'âge
     */
    public int getAge() {
        return age;
    }

    /**
     * Change l'âge du personnage.
     *
     * @param age le nouvel âge
     * @throws IllegalArgumentException si l'âge est négatif
     */
    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("age must be positive");
        }
        this.age = age;
    }

    /**
     * Donne le sexe du personnage.
     *
     * @return le sexe
     */
    public Sex getSex() {
        return sex;
    }

    /**
     * Change le sexe du personnage.
     *
     * @param sex le nouveau sexe
     * @throws IllegalArgumentException si le sexe est null
     */
    public void setSex(Sex sex) {
        if (sex == null) {
            throw new IllegalArgumentException("sex must not be null");
        }
        this.sex = sex;
    }

    /**
     * Donne la magie de Noël totale du village.
     *
     * @return la magie totale
     */
    public static int getTotalMagic() {
        return totalMagic;
    }

    /**
     * Change la magie de Noël totale du village, sans descendre sous 0.
     *
     * @param value la nouvelle magie totale
     */
    public static void setTotalMagic(int value) {
        totalMagic = Math.max(0, value);
    }

    /**
     * Remet la magie de Noël totale à sa valeur de départ.
     */
    public static void resetTotalMagic() {
        totalMagic = INITIAL_TOTAL_MAGIC;
    }

    /**
     * Indique si la partie est perdue, parce que la magie de Noël totale est trop basse.
     *
     * @return vrai si la partie est perdue
     */
    public static boolean isGameLost() {
        return totalMagic <= LOSS_THRESHOLD;
    }

    /**
     * Indique si la partie est gagnée, parce que la magie de Noël totale est assez haute
     * pour que le Père Noël lance sa tournée.
     *
     * @return vrai si la partie est gagnée
     */
    public static boolean isGameWon() {
        return totalMagic >= WIN_THRESHOLD;
    }

    /**
     * Émet le son du personnage. Chaque sorte de personnage peut avoir son propre son.
     *
     * @return le son
     */
    public String sound() {
        return name + " makes a sound";
    }

    /**
     * Donne le niveau de faim.
     *
     * @return le niveau de faim, de 0 (affamé) à 100 (rassasié)
     */
    public int getHungerLevel() {
        return hungerLevel;
    }

    /**
     * Donne le niveau de fatigue.
     *
     * @return le niveau de fatigue, de 0 (épuisé) à 100 (reposé)
     */
    public int getTiredLevel() {
        return tiredLevel;
    }

    /**
     * Change le niveau de faim.
     *
     * @param hungerLevel le nouveau niveau, de 0 (affamé) à 100 (rassasié)
     * @throws IllegalArgumentException si le niveau n'est pas entre 0 et 100
     */
    public void setHungerLevel(int hungerLevel) {
        if (hungerLevel < 0 || hungerLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("Hunger level must be between 0 and " + MAX_LEVEL);
        }
        this.hungerLevel = hungerLevel;
    }

    /**
     * Change le niveau de fatigue.
     *
     * @param tiredLevel le nouveau niveau, de 0 (épuisé) à 100 (reposé)
     * @throws IllegalArgumentException si le niveau n'est pas entre 0 et 100
     */
    public void setTiredLevel(int tiredLevel) {
        if (tiredLevel < 0 || tiredLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("Tired level must be between 0 and " + MAX_LEVEL);
        }
        this.tiredLevel = tiredLevel;
    }

    /**
     * Baisse le niveau de faim d'une quantité, sans descendre sous 0.
     *
     * @param amount la quantité à retirer, positive ou nulle
     * @throws IllegalArgumentException si la quantité est négative
     */
    public void decreaseHungerLevel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        setHungerLevel(Math.max(0, hungerLevel - amount));
    }

    /**
     * Baisse le niveau de fatigue d'une quantité, sans descendre sous 0.
     *
     * @param amount la quantité à retirer, positive ou nulle
     * @throws IllegalArgumentException si la quantité est négative
     */
    public void decreaseTiredLevel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        setTiredLevel(Math.max(0, tiredLevel - amount));
    }

    /**
     * Indique si le personnage a trop faim pour agir.
     *
     * @return vrai s'il doit manger
     */
    public boolean isHungry() {
        return hungerLevel <= HUNGER_THRESHOLD;
    }

    /**
     * Indique si le personnage est trop fatigué pour agir.
     *
     * @return vrai s'il doit se reposer
     */
    public boolean isTired() {
        return tiredLevel <= TIRED_THRESHOLD;
    }

    /**
     * Indique si le personnage dort.
     *
     * @return vrai s'il dort
     */
    public boolean isSleeping() {
        return sleeping;
    }

    /**
     * Endort le personnage.
     */
    public void sleep() {
        this.sleeping = true;
    }

    /**
     * Réveille le personnage.
     */
    public void wakeUp() {
        this.sleeping = false;
    }

    /**
     * Se repose : un personnage qui dort récupère de la fatigue, sans dépasser 100.
     *
     * @return vrai si le personnage s'est reposé, faux s'il ne dormait pas
     */
    public boolean rest() {
        if (!sleeping) {
            return false;
        }
        tiredLevel = Math.min(MAX_LEVEL, tiredLevel + REST_RECOVERY);
        return true;
    }

    /**
     * Donne la position horizontale.
     *
     * @return la position horizontale
     */
    public int getX() {
        return x;
    }

    /**
     * Donne la position verticale.
     *
     * @return la position verticale
     */
    public int getY() {
        return y;
    }

    /**
     * Se déplace d'un pas dans une direction, ce qui coûte de la faim et de la fatigue.
     *
     * @param direction la direction du déplacement
     * @return vrai si le personnage s'est déplacé, faux s'il ne peut pas agir
     * @throws IllegalArgumentException si la direction est null
     */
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

    /**
     * Indique si le personnage peut agir : il ne dort pas, n'a pas trop faim et n'est pas trop fatigué.
     *
     * @return vrai s'il peut agir
     */
    public boolean canAct() {
        return !sleeping && !isHungry() && !isTired();
    }

    /**
     * Exerce une activité, ce qui coûte de la faim et de la fatigue.
     * Une activité qui lui est propre augmente aussi la magie de Noël totale.
     *
     * @param ownActivity vrai si l'activité lui est propre
     * @return vrai si l'activité a eu lieu, faux si le personnage ne peut pas agir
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

    /**
     * Commence une activité, ce qui augmente la magie de Noël totale, ou se repose.
     *
     * @param activity vrai pour une activité, faux pour se reposer
     */
    public void activity(boolean activity) {
        this.active = activity;
        if (activity) {
            changeTotalMagic(OWN_ACTIVITY_MAGIC_GAIN * getMagicMultiplier());
        }
    }

    /**
     * Donne combien de fois la magie de ce personnage compte. Une sous-classe peut la faire compter plus.
     *
     * @return le multiplicateur, 1 par défaut
     */
    protected int getMagicMultiplier() {
        return 1;
    }

    /**
     * Donne la magie de Noël de ce personnage.
     *
     * @return l'indicateur de magie
     */
    public int getMagicIndicator() {
        return magicIndicator;
    }

    /**
     * Augmente de 1 la magie de ce personnage, et le total avec elle.
     */
    public void increaseMagic() {
        setMagicIndicator(magicIndicator + 1);
    }

    /**
     * Baisse de 1 la magie de ce personnage, et le total avec elle.
     */
    public void decreaseMagic() {
        setMagicIndicator(magicIndicator - 1);
    }

    /**
     * Augmente de 1 la magie de ce personnage, et le total avec elle.
     */
    public void increaseMagicLevel() {
        setMagicIndicator(this.magicIndicator + 1);
    }

    /**
     * Baisse de 1 la magie de ce personnage, et le total avec elle.
     */
    public void decreaseMagicIndicator() {
        setMagicIndicator(this.magicIndicator - 1);
    }

    /**
     * Change la magie de ce personnage. Le total change de la différence.
     *
     * @param magic la nouvelle magie
     */
    public void setMagicIndicator(int magic) {
        changeTotalMagic((magic - this.magicIndicator) * getMagicMultiplier());
        this.magicIndicator = magic;
    }

    /**
     * Change la magie de Noël totale, sans descendre sous 0.
     *
     * @param delta le changement à appliquer
     */
    private static void changeTotalMagic(int delta) {
        totalMagic = Math.max(0, totalMagic + delta);
    }

    /**
     * Baisse les niveaux de faim et de fatigue après un déplacement ou une activité, sans descendre sous 0.
     */
    private void spendEnergy() {
        hungerLevel = Math.max(0, hungerLevel - ACTION_COST);
        tiredLevel = Math.max(0, tiredLevel - ACTION_COST);
    }

    /**
     * Mange une nourriture, ce qui augmente le niveau de faim de sa valeur nutritive, sans dépasser 100.
     * Un personnage qui dort ne peut pas manger.
     *
     * @param food la nourriture à manger
     * @return vrai si le personnage a mangé, faux s'il dort
     * @throws IllegalArgumentException si la nourriture est null
     */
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

    /**
     * Entre dans un bâtiment.
     *
     * @param building le bâtiment où entrer
     * @throws IllegalArgumentException si le bâtiment est null ou refuse le personnage
     */
    public void enterBuilding(Building building) {
        if (building == null) {
            throw new IllegalArgumentException("Building cannot be null");
        }
        building.welcomeCharacter(this);
    }

    /**
     * Quitte le bâtiment où il se trouve.
     *
     * @throws IllegalStateException si le personnage n'est dans aucun bâtiment
     */
    public void leaveBuilding() {
        if (currentBuilding == null) {
            throw new IllegalStateException("This character is not in any building");
        }
        currentBuilding.removeCharacter(this);
    }

    /**
     * Donne le bâtiment où se trouve le personnage.
     *
     * @return le bâtiment, ou null
     */
    public Building getCurrentBuilding() {
        return currentBuilding;
    }

    /**
     * Change le bâtiment où se trouve le personnage.
     *
     * @param currentBuilding le nouveau bâtiment, ou null
     */
    public void setCurrentBuilding(Building currentBuilding) {
        this.currentBuilding = currentBuilding;
    }

    /**
     * Reçoit un événement annoncé par un bâtiment, le garde et applique son effet.
     *
     * @param source le bâtiment qui a annoncé l'événement
     * @param event l'événement
     */
    @Override
    public void update(Observable<Event> source, Event event) {
        if (event != null) {
            receivedEvents.add(event);
            System.out.println(name + " has been informed by " + source.getClass().getSimpleName() + ": " + event);
            event.onPerceivedBy(this);
        }
    }

    /**
     * Donne les événements reçus. La liste ne peut pas être modifiée.
     *
     * @return les événements reçus
     */
    public List<Event> getReceivedEvents() {
        return Collections.unmodifiableList(receivedEvents);
    }

    /**
     * Donne le dernier événement reçu.
     *
     * @return le dernier événement, ou null si aucun n'a été reçu
     */
    public Event getLastReceivedEvent() {
        return receivedEvents.isEmpty() ? null : receivedEvents.get(receivedEvents.size() - 1);
    }

    /**
     * Entend un hurlement, le garde et applique son effet.
     *
     * @param howl le hurlement entendu
     */
    public void onHowlHeard(Howl howl) {
        if (howl != null) {
            heardHowls.add(howl);
            howl.onPerceivedBy(this);
        }
    }

    /**
     * Donne les hurlements entendus. La liste ne peut pas être modifiée.
     *
     * @return les hurlements entendus
     */
    public List<Howl> getHeardHowls() {
        return Collections.unmodifiableList(heardHowls);
    }

    /**
     * Donne le dernier hurlement entendu.
     *
     * @return le dernier hurlement, ou null si aucun n'a été entendu
     */
    public Howl getLastHeardHowl() {
        return heardHowls.isEmpty() ? null : heardHowls.get(heardHowls.size() - 1);
    }

    /**
     * Décrit le personnage : sorte, nom, sexe, âge, niveaux, magie, sommeil et position.
     *
     * @return le personnage sous forme de texte
     */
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

    /**
     * Le sexe d'un personnage.
     */
    public static enum Sex {
        /**
         * Masculin.
         */
        MALE,
        /**
         * Féminin.
         */
        FEMALE;
    }
}
