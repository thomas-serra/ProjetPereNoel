package src;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Objet auquel des observateurs peuvent s'abonner pour être prévenus de ses événements.
 *
 * @param <E> type des événements publiés
 */
public abstract class Observable<E> {

    /**
     * Observateurs actuellement abonnés.
     */
    private final List<Observer<E>> observers = new ArrayList<>();

    /**
     * Abonne un observateur, qui recevra ensuite chaque événement. S'abonner deux fois ne change rien.
     *
     * @param observer l'observateur à abonner
     * @throws IllegalArgumentException si l'observateur est null
     */
    public void subscribe(Observer<E> observer) {
        if (observer == null)
            throw new IllegalArgumentException("An observer cannot be null");
        if (!observers.contains(observer))
            observers.add(observer);
    }

    /**
     * Désabonne un observateur, qui ne recevra plus d'événements.
     *
     * @param observer l'observateur à désabonner
     */
    public void unsubscribe(Observer<E> observer) {
        observers.remove(observer);
    }

    /**
     * Indique si un observateur est abonné.
     *
     * @param observer l'observateur cherché
     * @return vrai s'il est abonné
     */
    public boolean isSubscribed(Observer<E> observer) {
        return observers.contains(observer);
    }

    /**
     * Donne les observateurs abonnés. La liste ne peut pas être modifiée.
     *
     * @return les observateurs abonnés
     */
    public List<Observer<E>> getObservers() {
        return Collections.unmodifiableList(observers);
    }

    /**
     * Envoie un événement à chaque observateur abonné.
     *
     * @param event l'événement à envoyer
     */
    protected void notifyObservers(E event) {
        // Copie, pour qu'un observateur puisse se désabonner pendant qu'il est prévenu
        for (Observer<E> observer : new ArrayList<>(observers)) {
            observer.update(this, event);
        }
    }
}
