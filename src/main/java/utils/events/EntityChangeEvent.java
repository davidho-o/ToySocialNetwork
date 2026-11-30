package utils.events;

import domain.Entity;

/**
 * An event that describes a change of an entity: what kind of change it was and which entity was changed.
 * The same event class is used by all the services, so a single observer can listen to all of them.
 */
public class EntityChangeEvent implements Event{
    private final ChangeEventType type;
    private final Entity<?> data;
    private final Entity<?> oldData;

    /**
     * Creates an event without the old version of the entity (used for ADD and DELETE).
     *
     * @param type the kind of change
     * @param data the entity that was added or removed
     */
    public EntityChangeEvent(ChangeEventType type, Entity<?> data) {
        this(type, data, null);
    }

    /**
     * Creates an event that also keeps the old version of the entity (used for UPDATE).
     *
     * @param type    the kind of change
     * @param data    the entity after the change
     * @param oldData the entity before the change, or null if there is no old version
     */
    public EntityChangeEvent(ChangeEventType type, Entity<?> data, Entity<?> oldData) {
        this.type = type;
        this.data = data;
        this.oldData = oldData;
    }

    /**
     * Returns the kind of change.
     *
     * @return ADD, UPDATE or DELETE
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * Returns the entity that was changed: the new or modified entity, or the removed one for DELETE.
     *
     * @return the changed entity
     */
    public Entity<?> getData() {
        return data;
    }

    /**
     * Returns the entity as it was before the change.
     *
     * @return the old version of the entity, or null if the event has none (ADD and DELETE)
     */
    public Entity<?> getOldData() {
        return oldData;
    }
}
