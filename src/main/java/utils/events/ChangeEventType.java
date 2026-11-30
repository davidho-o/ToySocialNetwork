package utils.events;

/**
 * The kinds of changes that can happen to an entity.
 */
public enum ChangeEventType {
    /** A new entity was saved. */
    ADD,
    /** An existing entity was modified. */
    UPDATE,
    /** An existing entity was removed. */
    DELETE
}
