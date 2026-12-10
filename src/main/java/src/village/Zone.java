package src.village;

import src.characters.creatures.werewolfs.Colony;
import src.characters.creatures.werewolfs.Pack;
import src.events.Event;
import src.events.FuneralMeeting;
import src.events.Prank;
import src.buildings.Building;
import src.buildings.Playground;
import src.buildings.Reserve;
import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.creatures.LivingSnowman;
import src.characters.humanoids.Humanoids;
import src.characters.humanoids.Pixie;
import src.modules.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Zone géographique, identifiée par un nom, qui contient des lieux ({@link Place}).
 * Toutes les meutes ({@link Pack}) des lieux d'une même zone appartiennent à la même colonie ({@link Colony}).
 */
public class Zone {

    /**
     * Nom de la zone.
     */
    private String name;

    /**
     * Lieux de la zone.
     */
    private final List<Place> places = new ArrayList<>();

    /**
     * Crée une zone sans lieu.
     *
     * @param name le nom de la zone
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Zone(String name) {
        setName(name);
    }

    /**
     * Crée une zone avec ses premiers lieux.
     *
     * @param name le nom de la zone
     * @param initialPlaces les premiers lieux de la zone
     * @throws IllegalArgumentException si le nom est vide, si la liste est null,
     *         ou si un lieu ne peut pas être ajouté
     */
    public Zone(String name, List<Place> initialPlaces) {
        this(name);
        if (initialPlaces == null) {
            throw new IllegalArgumentException("Initial places list cannot be null");
        }
        for (Place place : initialPlaces) {
            addPlace(place);
        }
    }

    /**
     * Donne le nom de la zone.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Change le nom de la zone.
     *
     * @param name le nouveau nom
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Zone name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Donne les lieux de la zone. La liste ne peut pas être modifiée.
     *
     * @return les lieux
     */
    public List<Place> getPlaces() {
        return Collections.unmodifiableList(places);
    }

    /**
     * Donne le nombre de lieux de la zone.
     *
     * @return le nombre de lieux
     */
    public int getNbPlaces() {
        return places.size();
    }

    /**
     * Indique si un lieu fait partie de la zone.
     *
     * @param place le lieu cherché
     * @return vrai s'il fait partie de la zone
     */
    public boolean containsPlace(Place place) {
        return places.contains(place);
    }

    /**
     * Donne toutes les meutes ({@link Pack}) qui occupent actuellement un lieu de cette zone.
     *
     * @return les meutes de la zone, dans une liste qui ne peut pas être modifiée
     */
    public List<Pack> getPacks() {
        List<Pack> zonePacks = new ArrayList<>();
        for (Place place : places) {
            if (place.getPack() != null) {
                zonePacks.add(place.getPack());
            }
        }
        return Collections.unmodifiableList(zonePacks);
    }

    /**
     * Donne la colonie ({@link Colony}) à laquelle appartiennent les meutes de cette zone,
     * ou {@code null} si aucune meute de la zone n'a de colonie.
     *
     * @return la colonie, ou null
     */
    public Colony getColony() {
        for (Place place : places) {
            Pack placePack = place.getPack();
            if (placePack != null && placePack.getColony() != null) {
                return placePack.getColony();
            }
        }
        return null;
    }

    /**
     * Ajoute un lieu à la zone. Si le lieu a une meute, elle rejoint la colonie de la zone,
     * ou c'est sa colonie qui accueille les meutes sans colonie de la zone.
     *
     * @param place le lieu à ajouter
     * @throws IllegalArgumentException si le lieu est null, est déjà dans une zone,
     *         ou a une meute d'une autre colonie que celle de la zone,
     *         ou contient un bâtiment unique que la zone a déjà
     */
    public void addPlace(Place place) {
        if (place == null) {
            throw new IllegalArgumentException("Place cannot be null");
        }
        if (places.contains(place)) {
            throw new IllegalArgumentException("This place is already in this zone");
        }
        if (place.getZone() != null) {
            throw new IllegalArgumentException("This place already belongs to another zone");
        }
        for (Building building : place.getBuildings()) {
            if (Place.isUniqueBuilding(building)
                    && places.stream().anyMatch(other -> other.hasBuildingOfKind(building.getClass()))) {
                throw new IllegalArgumentException("There can only be one " + building.getClass().getSimpleName() + " in the village");
            }
        }

        Pack incomingPack = place.getPack();
        Colony existingZoneColony = getColony();
        if (incomingPack != null && existingZoneColony != null
                && incomingPack.getColony() != null && incomingPack.getColony() != existingZoneColony) {
            throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
        }

        places.add(place);
        place.setZone(this);

        if (incomingPack != null) {
            if (existingZoneColony != null && incomingPack.getColony() == null) {
                existingZoneColony.addPack(incomingPack);
            } else if (existingZoneColony == null && incomingPack.getColony() != null) {
                for (Pack otherPack : getPacks()) {
                    if (otherPack.getColony() == null) {
                        incomingPack.getColony().addPack(otherPack);
                    }
                }
            }
        }
    }

    /**
     * Retire un lieu de la zone.
     *
     * @param place le lieu à retirer
     * @throws IllegalArgumentException si le lieu n'est pas dans la zone
     */
    public void removePlace(Place place) {
        if (place == null || !places.contains(place)) {
            throw new IllegalArgumentException("This place is not in this zone");
        }
        places.remove(place);
        if (place.getZone() == this) {
            place.setZone(null);
        }
    }

    /**
     * Annonce un événement dans chaque lieu ({@link Place}) de la zone, et donc dans tous leurs bâtiments.
     *
     * @param event l'événement à annoncer
     * @throws IllegalArgumentException si l'événement est null
     */
    public void announceEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        for (Place place : new ArrayList<>(places)) {
            place.announceEvent(event);
        }
    }

    /**
     * Fait passer une unité de temps complète dans le village : les personnages font les activités de leur bâtiment,
     * des personnages ont plus faim, sont plus fatigués ou perdent de la magie, des bâtiments se salissent,
     * les occupants des bâtiments sales perdent de la magie, des réserves se remplissent,
     * un humanoïde peut se faire dévorer lors d'une rencontre funèbre, un lutin peut faire une farce,
     * et les bonshommes de neige restés trop longtemps à l'intérieur fondent. Les changements sont tirés au hasard : une réserve
     * ou un personnage peut rester inchangé s'il n'y a pas de cible possible.
     */
    public void advanceTime() {
        advanceTime(new Random());
    }

    /**
     * Fait passer une unité de temps complète, avec un générateur aléatoire donné.
     * Donner le générateur permet de tester la simulation sans dépendre du hasard.
     *
     * @param random le générateur aléatoire
     * @throws IllegalArgumentException si le générateur est null
     */
    public void advanceTime(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random generator cannot be null");
        }

        List<Building> buildings = getAllBuildings();
        List<Character> characters = getAllCharacters();

        for (Building building : buildings) {
            building.performActivities();
        }

        if (!characters.isEmpty()) {
            int modifiedCharacters = 1 + random.nextInt(Math.min(3, characters.size()));
            for (int i = 0; i < modifiedCharacters; i++) {
                Character character = characters.get(random.nextInt(characters.size()));
                switch (random.nextInt(3)) {
                    case 0 -> character.decreaseHungerLevel(5 + random.nextInt(16));
                    case 1 -> character.decreaseTiredLevel(5 + random.nextInt(16));
                    default -> character.decreaseMagic();
                }
                if (random.nextDouble() < 0.25) {
                    System.out.println(character.sound());
                }
            }
        }

        if (!buildings.isEmpty()) {
            int modifiedBuildings = 1 + random.nextInt(Math.min(3, buildings.size()));
            for (int i = 0; i < modifiedBuildings; i++) {
                Building building = buildings.get(random.nextInt(buildings.size()));
                if (!(building instanceof Reserve)) {
                    double degradation = 5 + random.nextInt(16);
                    building.setCleanlinessDegree(Math.max(0.0,
                            building.getCleanlinessDegree() - degradation));
                }
            }
        }

        for (Building building : buildings) {
            if (building instanceof Reserve reserve) {
                if (reserve.getInventory().isEmpty() && random.nextDouble() < 0.5) {
                    continue;
                }
                if (!reserve.getInventory().isEmpty() && random.nextDouble() < 0.5) {
                    Food food = reserve.getInventory().keySet()
                            .stream()
                            .skip(random.nextInt(reserve.getInventory().size()))
                            .findFirst()
                            .orElse(null);
                    if (food != null) {
                        try {
                            reserve.addFood(food, 1 + random.nextInt(10));
                        } catch (IllegalArgumentException ignored) {
                            // La capacité peut être atteinte : on laisse alors la réserve telle quelle.
                        }
                    }
                }
            }
        }

        for (Building building : buildings) {
            if (building.getCleanlinessStatus() == Building.Cleanliness.BAD) {
                for (Character occupant : building.getLstCharacters()) {
                    occupant.decreaseMagic();
                }
            }
        }

        if (random.nextDouble() < 0.20) {
            devourHumanoid(random);
        }

        if (random.nextDouble() < 0.30) {
            playRandomPrank(random);
        }

        meltSnowmenStayingInside();
    }

    /**
     * Un lutin tiré au hasard devient farceur le temps de jouer une farce dans son bâtiment, puis redevient normal.
     * S'il n'y a aucun lutin dans les bâtiments, rien ne se passe.
     *
     * @param random le générateur aléatoire
     */
    private void playRandomPrank(Random random) {
        List<Pixie> pixies = new ArrayList<>();
        for (Building building : getAllBuildings()) {
            for (Character character : building.getLstCharacters()) {
                if (character instanceof Pixie pixie) {
                    pixies.add(pixie);
                }
            }
        }
        if (pixies.isEmpty()) {
            return;
        }
        Pixie prankster = pixies.get(random.nextInt(pixies.size()));
        Prank.Type[] types = Prank.Type.values();
        prankster.setPrankster(true);
        prankster.makeAPrank(types[random.nextInt(types.length)]);
        prankster.setPrankster(false);
    }

    /**
     * Fait passer un tour aux bonshommes de neige vivants des bâtiments : l'aire de jeux est en plein air,
     * les autres bâtiments sont à l'intérieur. Un bonhomme de neige qui fond quitte son bâtiment.
     */
    private void meltSnowmenStayingInside() {
        for (Building building : getAllBuildings()) {
            for (Character character : new ArrayList<>(building.getLstCharacters())) {
                if (character instanceof LivingSnowman snowman) {
                    snowman.spendTurn(!(building instanceof Playground));
                    if (snowman.isMelted()) {
                        building.removeCharacter(snowman);
                        System.out.println(snowman.getName() + " has melted in the " + building.getName() + ".");
                    }
                }
            }
        }
    }

    /**
     * Rencontre funèbre : dans un bâtiment où se trouvent à la fois une créature et un humanoïde,
     * un humanoïde se fait dévorer, de préférence un humanoïde qui dort. Il disparaît du bâtiment,
     * puis la rencontre funèbre est annoncée aux personnages du bâtiment : les humanoïdes qui y assistent
     * perdent beaucoup de magie. S'il n'y a aucun bâtiment de ce genre, rien ne se passe.
     *
     * @param random le générateur aléatoire
     */
    private void devourHumanoid(Random random) {
        List<Building> scenes = new ArrayList<>();
        for (Building building : getAllBuildings()) {
            boolean hasCreature = false;
            boolean hasHumanoid = false;
            for (Character character : building.getLstCharacters()) {
                hasCreature |= character instanceof Creature;
                hasHumanoid |= character instanceof Humanoids;
            }
            if (hasCreature && hasHumanoid) {
                scenes.add(building);
            }
        }
        if (scenes.isEmpty()) {
            return;
        }
        Building scene = scenes.get(random.nextInt(scenes.size()));
        List<Humanoids> victims = new ArrayList<>();
        for (Character character : scene.getLstCharacters()) {
            if (character instanceof Humanoids humanoid) {
                victims.add(humanoid);
            }
        }
        Humanoids victim = victims.stream()
                .filter(Character::isSleeping)
                .findFirst()
                .orElse(victims.get(random.nextInt(victims.size())));
        scene.removeCharacter(victim);
        System.out.println(victim.getName() + " has been devoured in the " + scene.getName() + ".");
        scene.announceEvent(new FuneralMeeting(victim));
    }

    /**
     * Lance une partie complète dans la console, avec 5 actions par unité de temps.
     */
    public void play() {
        play(new Random(), new Scanner(System.in), System.out, 5);
    }

    /**
     * Lance une partie complète : les unités de temps se suivent, et à chacune le temps avance,
     * puis le Père Noël agit. La partie s'arrête quand la magie de Noël totale atteint
     * {@link Character#WIN_THRESHOLD} (victoire : le Père Noël lance sa tournée), quand elle tombe à
     * {@link Character#LOSS_THRESHOLD} (défaite), ou quand le Père Noël quitte le village.
     *
     * @param random le générateur aléatoire
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher la partie
     * @param maximumSantaActions le nombre maximal d'actions du Père Noël par unité de temps
     * @return vrai si la partie est gagnée
     * @throws IllegalArgumentException si un paramètre est null
     */
    public boolean play(Random random, Scanner scanner, PrintStream out, int maximumSantaActions) {
        if (random == null || scanner == null || out == null) {
            throw new IllegalArgumentException("Random generator, scanner and output stream cannot be null");
        }
        out.println("Goal: raise the total Christmas magic to " + Character.WIN_THRESHOLD
                + " before it falls to " + Character.LOSS_THRESHOLD + ".");
        int interval = 0;
        while (true) {
            interval++;
            out.println();
            out.println("=== Time interval " + interval + " ===");
            advanceTime(random);
            out.println("Total Christmas magic: " + Character.getTotalMagic() + "/" + Character.WIN_THRESHOLD);
            if (Character.isGameWon() || Character.isGameLost()) {
                return endGame(out);
            }
            boolean santaLeaves = SantaClaus.getInstance().openMenu(getAllBuildings(), scanner, out, maximumSantaActions);
            if (santaLeaves) {
                out.println("Santa Claus leaves the village. See you soon!");
                return false;
            }
        }
    }

    /**
     * Affiche la fin de la partie : victoire ou défaite.
     *
     * @param out la sortie où afficher le message
     * @return vrai si la partie est gagnée
     */
    private boolean endGame(PrintStream out) {
        if (Character.isGameWon()) {
            out.println("The Christmas magic is strong enough: Santa Claus starts his tour. You win!");
            return true;
        }
        out.println("There is no Christmas magic left in the village. You lose!");
        return false;
    }

    /**
     * Lance un tour de la boucle principale du village dans la console : le temps avance,
     * puis le menu du Père Noël s'ouvre, avec 5 actions au plus.
     */
    public void runMainLoop() {
        runMainLoop(new Scanner(System.in), System.out, 5);
    }

    /**
     * Lance un tour de la boucle principale du village, avec une entrée et une sortie données.
     *
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher le menu
     * @param maximumSantaActions le nombre maximal d'actions du Père Noël
     * @throws IllegalArgumentException si l'entrée ou la sortie est null
     */
    public void runMainLoop(Scanner scanner, PrintStream out, int maximumSantaActions) {
        if (scanner == null || out == null) {
            throw new IllegalArgumentException("Scanner and output stream cannot be null");
        }
        advanceTime();
        SantaClaus.getInstance().openMenu(getAllBuildings(), scanner, out, maximumSantaActions);
    }

    /**
     * Lance un tour de la boucle principale du village, avec un générateur aléatoire, une entrée et une sortie données.
     *
     * @param random le générateur aléatoire
     * @param scanner l'entrée où lire les choix
     * @param out la sortie où afficher le menu
     * @param maximumSantaActions le nombre maximal d'actions du Père Noël
     * @throws IllegalArgumentException si l'entrée ou la sortie est null
     */
    public void runMainLoop(Random random, Scanner scanner, PrintStream out, int maximumSantaActions) {
        if (scanner == null || out == null) {
            throw new IllegalArgumentException("Scanner and output stream cannot be null");
        }
        advanceTime(random);
        SantaClaus.getInstance().openMenu(getAllBuildings(), scanner, out, maximumSantaActions);
    }

    /**
     * Lance un tour de la boucle principale du village (comme {@link #runMainLoop()}).
     */
    public void run() {
        runMainLoop();
    }

    /**
     * Fait passer une unité de temps (comme {@link #advanceTime()}).
     */
    public void simulateTimeStep() {
        advanceTime();
    }

    /**
     * Donne tous les bâtiments de tous les lieux de la zone. La liste ne peut pas être modifiée.
     *
     * @return les bâtiments de la zone
     */
    public List<Building> getAllBuildings() {
        List<Building> buildings = new ArrayList<>();
        for (Place place : places) {
            buildings.addAll(place.getBuildings());
        }
        return Collections.unmodifiableList(buildings);
    }

    /**
     * Donne tous les personnages de tous les lieux de la zone. La liste ne peut pas être modifiée.
     *
     * @return les personnages de la zone
     */
    public List<Character> getAllCharacters() {
        List<Character> characters = new ArrayList<>();
        for (Place place : places) {
            characters.addAll(place.getVillageCharacters());
        }
        return Collections.unmodifiableList(characters);
    }

    /**
     * Donne le nom de la zone et son nombre de lieux.
     *
     * @return la zone sous forme de texte
     */
    @Override
    public String toString() {
        return "Zone{" +
                "name='" + name + '\'' +
                ", nbPlaces=" + places.size() +
                '}';
    }
}
