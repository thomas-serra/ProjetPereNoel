package src.events;

import src.characters.Character;
import src.characters.creatures.Werewolf;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Canal de diffusion qui permet d'entendre les hurlements des loups-garous de n'importe où,
 * quels que soient les bâtiments, les lieux, les zones, les meutes ou les colonies.
 * Il n'existe qu'un seul canal (singleton).
 */
public final class HowlChannel {

    /**
     * Le seul et unique canal.
     */
    private static final HowlChannel INSTANCE = new HowlChannel();

    /**
     * Personnages qui écoutent les hurlements. Les références faibles laissent disparaître un personnage qui ne sert plus.
     */
    private final List<WeakReference<Character>> listeners = new ArrayList<>();

    /**
     * Tous les hurlements diffusés jusqu'ici.
     */
    private final List<Howl> history = new ArrayList<>();

    /**
     * Hurlements en attente d'envoi, émis pendant l'envoi d'un autre hurlement.
     */
    private final Deque<Howl> pendingBroadcasts = new ArrayDeque<>();

    /**
     * Vrai pendant l'envoi d'un hurlement.
     */
    private boolean broadcasting = false;

    /**
     * Constructeur privé : il n'y a qu'un seul canal.
     */
    private HowlChannel() {
    }

    /**
     * Donne le seul et unique canal.
     *
     * @return le canal
     */
    public static HowlChannel getInstance() {
        return INSTANCE;
    }

    /**
     * Fait écouter les hurlements à un personnage. L'inscrire deux fois ne change rien.
     *
     * @param character le personnage qui écoute
     * @throws IllegalArgumentException si le personnage est null
     */
    public void register(Character character) {
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        Iterator<WeakReference<Character>> it = listeners.iterator();
        while (it.hasNext()) {
            Character existing = it.next().get();
            if (existing == null) {
                it.remove();
            } else if (existing == character) {
                return;
            }
        }
        listeners.add(new WeakReference<>(character));
    }

    /**
     * Arrête de faire écouter les hurlements à un personnage.
     *
     * @param character le personnage qui n'écoute plus
     */
    public void unregister(Character character) {
        if (character == null) {
            return;
        }
        listeners.removeIf(ref -> {
            Character existing = ref.get();
            return existing == null || existing == character;
        });
    }

    /**
     * Vide le canal : plus aucun auditeur, plus aucun historique.
     */
    public void reset() {
        listeners.clear();
        history.clear();
        pendingBroadcasts.clear();
        broadcasting = false;
    }

    /**
     * Donne tous les hurlements diffusés jusqu'ici. La liste ne peut pas être modifiée.
     *
     * @return l'historique des hurlements
     */
    public List<Howl> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Donne les loups-garous vivants qui écoutent les hurlements.
     *
     * @return les loups-garous inscrits
     */
    public List<Werewolf> getRegisteredWerewolves() {
        List<Werewolf> werewolves = new ArrayList<>();
        Iterator<WeakReference<Character>> it = listeners.iterator();
        while (it.hasNext()) {
            Character character = it.next().get();
            if (character == null) {
                it.remove();
            } else if (character instanceof Werewolf werewolf && werewolf.isAlive()) {
                werewolves.add(werewolf);
            }
        }
        return werewolves;
    }

    /**
     * Envoie un hurlement à chaque auditeur, sauf à son émetteur et aux loups-garous morts.
     * Un hurlement émis pendant l'envoi d'un autre attend son tour, pour que les réponses arrivent dans l'ordre.
     *
     * @param howl le hurlement à envoyer
     * @throws IllegalArgumentException si le hurlement est null
     */
    public void broadcast(Howl howl) {
        if (howl == null) {
            throw new IllegalArgumentException("Howl cannot be null");
        }
        history.add(howl);
        System.out.println("[HOWL] " + howl.getDescription());
        pendingBroadcasts.addLast(howl);
        if (broadcasting) {
            return;
        }

        broadcasting = true;
        try {
            while (!pendingBroadcasts.isEmpty()) {
                Howl current = pendingBroadcasts.removeFirst();
                List<Character> snapshot = new ArrayList<>();
                Iterator<WeakReference<Character>> it = listeners.iterator();
                while (it.hasNext()) {
                    Character character = it.next().get();
                    if (character == null) {
                        it.remove();
                    } else {
                        snapshot.add(character);
                    }
                }

                for (Character listener : snapshot) {
                    if (listener == current.getEmitter()) {
                        continue;
                    }
                    if (listener instanceof Werewolf werewolf && !werewolf.isAlive()) {
                        continue;
                    }
                    listener.onHowlHeard(current);
                }
            }
        } finally {
            broadcasting = false;
        }
    }
}
