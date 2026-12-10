package src.events;

import src.characters.Character;
import src.characters.creatures.Creature;
import src.characters.humanoids.Humanoids;

/**
 * Farce jouée dans un bâtiment.
 * Les farces existent en quantité illimitée et n'ont pas besoin d'être stockées.
 * Perçue par un humanoïde qui n'est pas au travail, elle augmente un peu sa magie de Noël ;
 * perçue par une créature, elle baisse un peu sa magie de Noël.
 */
public class Prank extends Event {

    /**
     * Les sortes de farces qu'un lutin farceur peut jouer.
     */
    public enum Type {
        /**
         * Lait magique.
         */
        MAGIC_MILK("Magic milk"),
        /**
         * Soupe au bas.
         */
        SOUP_DOWN("Soup down"),
        /**
         * Papier toilette roulé.
         */
        TOILET_PAPER_ROLLS("Rolled toilet paper"),
        /**
         * Yeux remuants.
         */
        RESTLESS_EYES("Wiggling eyes"),
        /**
         * Tyrolienne.
         */
        ZIPLINE("Zipline"),
        /**
         * Coussin péteur.
         */
        WHOOPEE_CUSHION("Whoopee cushion"),
        /**
         * Piège à fausse neige.
         */
        FAKE_SNOW_TRAP("Fake snow trap"),
        /**
         * Bombe à paillettes.
         */
        GLITTER_BOMB("Glitter bomb"),
        /**
         * Cadeaux à l'envers.
         */
        UPSIDE_DOWN_GIFTS("Upside-down gifts");

        /**
         * Nom de la farce affiché à l'utilisateur.
         */
        private final String label;

        /**
         * Crée une sorte de farce.
         *
         * @param label le nom affiché à l'utilisateur
         */
        Type(String label) {
            this.label = label;
        }

        /**
         * Donne le nom de la farce affiché à l'utilisateur.
         *
         * @return le nom affiché
         */
        public String getLabel() {
            return label;
        }
    }

    /**
     * Sorte de farce, ou null pour une farce donnée seulement par son nom.
     */
    private final Type type;

    /**
     * Nom de la farce.
     */
    private final String prankName;

    /**
     * Personnage qui joue la farce, ou null s'il est inconnu.
     */
    private final Character author;

    /**
     * Crée une farce à partir de son nom, sans auteur.
     *
     * @param prankName le nom de la farce
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Prank(String prankName) {
        this(null, prankName, null);
    }

    /**
     * Crée une farce à partir de son nom.
     *
     * @param prankName le nom de la farce
     * @param author le personnage qui la joue
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Prank(String prankName, Character author) {
        this(null, prankName, author);
    }

    /**
     * Crée une farce d'une sorte donnée, sans auteur.
     *
     * @param type la sorte de farce
     * @throws IllegalArgumentException si la sorte est null
     */
    public Prank(Type type) {
        this(type, null);
    }

    /**
     * Crée une farce d'une sorte donnée.
     *
     * @param type la sorte de farce
     * @param author le personnage qui la joue
     * @throws IllegalArgumentException si la sorte est null
     */
    public Prank(Type type, Character author) {
        this(requireNonNullType(type), type.getLabel(), author);
    }

    /**
     * Crée une farce.
     *
     * @param type la sorte de farce, ou null
     * @param prankName le nom de la farce
     * @param author le personnage qui la joue, ou null
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    private Prank(Type type, String prankName, Character author) {
        super("Prank");
        if (prankName == null || prankName.isBlank()) {
            throw new IllegalArgumentException("Prank name cannot be null or blank");
        }
        this.type = type;
        this.prankName = prankName;
        this.author = author;
    }

    /**
     * Vérifie que la sorte de farce est donnée.
     *
     * @param type la sorte de farce
     * @return la même sorte de farce
     * @throws IllegalArgumentException si la sorte est null
     */
    private static Type requireNonNullType(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Prank type cannot be null");
        }
        return type;
    }

    /**
     * Donne la sorte de farce.
     *
     * @return la sorte de farce, ou null
     */
    public Type getType() {
        return type;
    }

    /**
     * Donne le nom de la farce.
     *
     * @return le nom
     */
    public String getPrankName() {
        return prankName;
    }

    /**
     * Donne le personnage qui joue la farce.
     *
     * @return l'auteur, ou null
     */
    public Character getAuthor() {
        return author;
    }

    /**
     * Décrit la farce qui va être jouée.
     *
     * @return la description
     */
    @Override
    public String getDescription() {
        return "A prank is about to be played: " + prankName;
    }

    /**
     * Effet de la farce : un humanoïde qui n'est pas au travail gagne un peu de magie,
     * une créature en perd un peu. L'auteur n'est pas touché.
     *
     * @param character le personnage qui perçoit la farce
     */
    @Override
    public void onPerceivedBy(Character character) {
        if (character == null || character == author) {
            return;
        }
        if (character instanceof Humanoids humanoid) {
            if (!humanoid.isWorking()) {
                humanoid.increaseMagicLevel();
            }
        } else if (character instanceof Creature creature) {
            creature.decreaseMagicIndicator();
        }
    }
}
