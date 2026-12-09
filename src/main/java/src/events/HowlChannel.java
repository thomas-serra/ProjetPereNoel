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
 * Global broadcast channel allowing werewolf howls to be heard from anywhere,
 * regardless of buildings, places, zones, packs, or colonies.
 */
public final class HowlChannel {
    private static final HowlChannel INSTANCE = new HowlChannel();

    private final List<WeakReference<Character>> listeners = new ArrayList<>();
    private final List<Howl> history = new ArrayList<>();
    private final Deque<Howl> pendingBroadcasts = new ArrayDeque<>();
    private boolean broadcasting = false;

    private HowlChannel() {
    }

    public static HowlChannel getInstance() {
        return INSTANCE;
    }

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

    public void unregister(Character character) {
        if (character == null) {
            return;
        }
        listeners.removeIf(ref -> {
            Character existing = ref.get();
            return existing == null || existing == character;
        });
    }

    public void reset() {
        listeners.clear();
        history.clear();
        pendingBroadcasts.clear();
        broadcasting = false;
    }

    public List<Howl> getHistory() {
        return Collections.unmodifiableList(history);
    }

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
