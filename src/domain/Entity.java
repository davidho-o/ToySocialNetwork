package domain;

import java.io.Serializable;

/**
 * Abstract base class for all entities in the application.
 * Represents a domain object that has a unique identifier.
 *
 * @param <ID> the type of the unique identifier for this entity
 */
public abstract class Entity<ID> implements Serializable {

    private ID id;

    /**
     * Constructor for the Entity class.
     *
     * @param id the unique identifier of the entity
     */
    public Entity(ID id) {
        this.id = id;
    }

    /**
     * Gets the unique identifier of the entity.
     *
     * @return the id of the entity
     */
    public ID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the entity.
     *
     * @param id the new id to be assigned to the entity
     */
    public void setId(ID id) {
        this.id = id;
    }
}