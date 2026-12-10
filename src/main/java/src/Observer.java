package src;

/**
 * Objet qui veut être prévenu des événements publiés par un {@link Observable}.
 *
 * @param <E> type des événements reçus
 */
public interface Observer<E> {

    /**
     * Appelée par l'observable chaque fois qu'il publie un événement.
     *
     * @param source l'observable qui a publié l'événement
     * @param event  l'événement publié
     */
    void update(Observable<E> source, E event);
}
