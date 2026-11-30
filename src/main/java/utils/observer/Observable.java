package utils.observer;

import utils.events.Event;

/**
 * An object that keeps a list of observers and tells all of them when it changes
 * (the "channel" in the Observer pattern).
 *
 * @param <E> the type of the events sent to the observers
 */
public interface Observable<E extends Event> {
    /**
     * Registers an observer, so it is notified about the next changes.
     *
     * @param observer the observer to register
     */
    void addObserver(Observer<E> observer);

    /**
     * Unregisters an observer, so it is no longer notified.
     *
     * @param observer the observer to unregister
     */
    void removeObserver(Observer<E> observer);

    /**
     * Sends the given event to all the registered observers, by calling their update method.
     *
     * @param event the event that describes the change
     */
    void notifyObservers(E event);
}
