package src.characters.creatures.werewolfs;

import src.characters.creatures.Werewolf;
import src.village.Zone;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A colony ("colonie") containing werewolf {@link Pack}s.
 * All packs located in the same {@link Zone} belong to the same colony,
 * and no pack belonging to another colony can enter that zone.
 */
public class Colony {
    private String name;
    private final Set<Pack> packs = new LinkedHashSet<>();

    public Colony(String name) {
        setName(name);
    }

    public Colony(String name, Collection<Pack> initialPacks) {
        this(name);
        if (initialPacks == null) {
            throw new IllegalArgumentException("Initial packs collection cannot be null");
        }
        for (Pack pack : initialPacks) {
            addPack(pack);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Colony name cannot be null or blank");
        }
        this.name = name;
    }

    public Set<Pack> getPacks() {
        return Collections.unmodifiableSet(packs);
    }

    public int getNbPacks() {
        return packs.size();
    }

    public boolean containsPack(Pack pack) {
        return packs.contains(pack);
    }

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

        // Ensure all packs already located in the same zone belong to this same colony
        if (zone != null) {
            for (Pack otherPack : zone.getPacks()) {
                if (otherPack.getColony() == null) {
                    addPack(otherPack);
                }
            }
        }
    }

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

    public Set<Werewolf> getAllWerewolves() {
        Set<Werewolf> all = new LinkedHashSet<>();
        for (Pack pack : packs) {
            all.addAll(pack.getWerewolfSet());
        }
        return Collections.unmodifiableSet(all);
    }

    /**
     * Displays the werewolves of all packs belonging to this colony.
     */
    public void showWerewolves() {
        System.out.println("=== Colony: " + name + " ===");
        for (Pack pack : packs) {
            System.out.println("--- Pack: " + pack.getPackName() + " ---");
            pack.showFeaturesWerewolves();
        }
    }

    public void startMatingSeason() {
        for (Pack pack : packs) {
            pack.startMatingSeason();
        }
    }

    public void endMatingSeason() {
        for (Pack pack : packs) {
            pack.endMatingSeason();
        }
    }

    @Override
    public String toString() {
        return "Colony{" +
                "name='" + name + '\'' +
                ", nbPacks=" + packs.size() +
                '}';
    }
}
