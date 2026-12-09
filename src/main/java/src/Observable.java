package src;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An object that observers can subscribe to in order to be informed of its events.
 *
 * @param <E> type of the events published
 */
public abstract class Observable<E> {
    private final List<Observer<E>> observers = new ArrayList<>();

    public void subscribe(Observer<E> observer) {
        if (observer == null)
            throw new IllegalArgumentException("An observer cannot be null");
        if (!observers.contains(observer))
            observers.add(observer);
    }

    public void unsubscribe(Observer<E> observer) {
        observers.remove(observer);
    }

    public boolean isSubscribed(Observer<E> observer) {
        return observers.contains(observer);
    }

    public List<Observer<E>> getObservers() {
        return Collections.unmodifiableList(observers);
    }

    protected void notifyObservers(E event) {
        // Copy so that an observer can unsubscribe while being notified
        for (Observer<E> observer : new ArrayList<>(observers)) {
            observer.update(this, event);
        }
    }
}
