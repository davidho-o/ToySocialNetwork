package utils.observer;

import utils.events.Event;

/**
 * An object that wants to be told when an {@link Observable} changes (the "subscriber" in the Observer pattern).
 *
 * @param <E> the type of the events received
 */
public interface Observer<E extends Event> {
    /**
     * Called by the observed object after a change has happened.
     *
     * @param event the event that describes the change
     */
    void update(E event);
}
