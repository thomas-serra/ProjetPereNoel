package src;

public interface Observator {
    public abstract void observe(Observable observable);
    public abstract void stopObserving(Observable observable);
}
