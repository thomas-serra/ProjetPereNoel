package src.characters.creatures.werewolfs;

import src.characters.creatures.Werewolf;
import src.village.Zone;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Colonie qui regroupe des meutes de loups-garous ({@link Pack}).
 * Toutes les meutes d'une même {@link Zone} appartiennent à la même colonie,
 * et aucune meute d'une autre colonie ne peut entrer dans cette zone.
 */
public class Colony {

    /**
     * Nom de la colonie.
     */
    private String name;

    /**
     * Meutes de la colonie, dans l'ordre où elles ont été ajoutées.
     */
    private final Set<Pack> packs = new LinkedHashSet<>();

    /**
     * Crée une colonie sans meute.
     *
     * @param name le nom de la colonie
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public Colony(String name) {
        setName(name);
    }

    /**
     * Crée une colonie avec ses premières meutes.
     *
     * @param name le nom de la colonie
     * @param initialPacks les premières meutes de la colonie
     * @throws IllegalArgumentException si le nom est vide, si la collection est null,
     *         ou si une meute ne peut pas rejoindre la colonie
     */
    public Colony(String name, Collection<Pack> initialPacks) {
        this(name);
        if (initialPacks == null) {
            throw new IllegalArgumentException("Initial packs collection cannot be null");
        }
        for (Pack pack : initialPacks) {
            addPack(pack);
        }
    }

    /**
     * Donne le nom de la colonie.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Change le nom de la colonie.
     *
     * @param name le nouveau nom
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Colony name cannot be null or blank");
        }
        this.name = name;
    }

    /**
     * Donne les meutes de la colonie. L'ensemble ne peut pas être modifié.
     *
     * @return les meutes
     */
    public Set<Pack> getPacks() {
        return Collections.unmodifiableSet(packs);
    }

    /**
     * Donne le nombre de meutes de la colonie.
     *
     * @return le nombre de meutes
     */
    public int getNbPacks() {
        return packs.size();
    }

    /**
     * Indique si une meute appartient à la colonie.
     *
     * @param pack la meute cherchée
     * @return vrai si elle appartient à la colonie
     */
    public boolean containsPack(Pack pack) {
        return packs.contains(pack);
    }

    /**
     * Ajoute une meute à la colonie. Les autres meutes sans colonie de la même zone la rejoignent aussi.
     * Ajouter une meute déjà dans la colonie ne change rien.
     *
     * @param pack la meute à ajouter
     * @throws IllegalArgumentException si la meute est null, appartient déjà à une autre colonie,
     *         ou se trouve dans une zone occupée par une autre colonie
     */
    public void addPack(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("Pack cannot be null");
        }
        if (packs.contains(pack)) {
            return;
        }
        if (pack.getColony() != null && pack.getColony() != this) {
            throw new IllegalArgumentException("This pack already belongs to another colony");
        }
        Zone zone = pack.getPlace() != null ? pack.getPlace().getZone() : null;
        if (zone != null) {
            Colony existingZoneColony = zone.getColony();
            if (existingZoneColony != null && existingZoneColony != this) {
                throw new IllegalArgumentException("A pack from another colony cannot be in the same zone");
            }
        }
        packs.add(pack);
        pack.assignColonyInternal(this);

        // S'assure que toutes les meutes déjà dans la même zone appartiennent à cette même colonie
        if (zone != null) {
            for (Pack otherPack : zone.getPacks()) {
                if (otherPack.getColony() == null) {
                    addPack(otherPack);
                }
            }
        }
    }

    /**
     * Retire une meute de la colonie.
     *
     * @param pack la meute à retirer
     * @throws IllegalArgumentException si la meute n'appartient pas à la colonie
     * @throws IllegalStateException si d'autres meutes de la colonie sont encore dans la même zone
     */
    public void removePack(Pack pack) {
        if (pack == null || !packs.contains(pack)) {
            throw new IllegalArgumentException("This pack does not belong to this colony");
        }
        Zone zone = pack.getPlace() != null ? pack.getPlace().getZone() : null;
        if (zone != null) {
            for (Pack otherPack : zone.getPacks()) {
                if (otherPack != pack && otherPack.getColony() == this) {
                    throw new IllegalStateException(
                            "Cannot remove a pack from its colony while it remains in a zone occupied by the colony"
                    );
                }
            }
        }
        packs.remove(pack);
        pack.assignColonyInternal(null);
    }

    /**
     * Donne tous les loups-garous de toutes les meutes de la colonie. L'ensemble ne peut pas être modifié.
     *
     * @return les loups-garous de la colonie
     */
    public Set<Werewolf> getAllWerewolves() {
        Set<Werewolf> all = new LinkedHashSet<>();
        for (Pack pack : packs) {
            all.addAll(pack.getWerewolfSet());
        }
        return Collections.unmodifiableSet(all);
    }

    /**
     * Affiche les loups-garous de toutes les meutes de cette colonie.
     */
    public void showWerewolves() {
        System.out.println("=== Colony: " + name + " ===");
        for (Pack pack : packs) {
            System.out.println("--- Pack: " + pack.getPackName() + " ---");
            pack.showFeaturesWerewolves();
        }
    }

    /**
     * Ouvre la saison des amours dans chaque meute de la colonie.
     */
    public void startMatingSeason() {
        for (Pack pack : packs) {
            pack.startMatingSeason();
        }
    }

    /**
     * Ferme la saison des amours dans chaque meute de la colonie.
     */
    public void endMatingSeason() {
        for (Pack pack : packs) {
            pack.endMatingSeason();
        }
    }

    /**
     * Donne le nom de la colonie et son nombre de meutes.
     *
     * @return la colonie sous forme de texte
     */
    @Override
    public String toString() {
        return "Colony{" +
                "name='" + name + '\'' +
                ", nbPacks=" + packs.size() +
                '}';
    }
}
