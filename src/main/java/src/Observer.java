package src;

/**
 * An object that wants to be informed of the events published by an {@link Observable}.
 *
 * @param <E> type of the events received
 */
public interface Observer<E> {

    /**
     * Called by the observable each time it publishes an event.
     *
     * @param source the observable that published the event
     * @param event  the event that was published
     */
    void update(Observable<E> source, E event);
}
