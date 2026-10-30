package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.validators.ValidationException;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the Repository interface.
 * Stores entities in a HashMap.
 *
 * @param <ID> the type of the entity's unique identifier
 * @param <E>  the type of the entity, extending Entity<ID>
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {

    protected Validator<E> validator;
    protected Map<ID, E> entities;

    /**
     * Constructs a new InMemoryRepository with the specified validator.
     *
     * @param validator the validator used to validate entities before saving or updating
     */
    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
        this.entities = new HashMap<>();
    }

    /**
     * Finds and returns an entity based on its unique identifier.
     *
     * @param id the id of the entity to be returned, must not be null
     * @return the entity with the specified id, or null if there is no entity with the given id
     * @throws IllegalArgumentException if the given id is null
     */
    @Override
    public E findOne(ID id) {
        if (id == null)
            throw new IllegalArgumentException("Id must not be null!");
        return entities.get(id);
    }

    /**
     * Returns all entities saved in the repository.
     *
     * @return an Iterable containing all entities
     */
    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    /**
     * Saves the given entity in the repository.
     *
     * @param entity the entity to be saved, must not be null
     * @return null if the given entity is saved successfully,
     *         otherwise returns the entity (if an entity with the same id already exists)
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException      if the entity is not valid according to the validator
     */
    @Override
    public E save(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must be not null!");
        }

        validator.validate(entity);

        if (entities.get(entity.getId()) != null) {
            return entity;
        }

        entities.put(entity.getId(), entity);
        return null;
    }

    /**
     * Removes the entity with the specified id from the repository.
     *
     * @param id the id of the entity to be removed, must not be null
     * @return the removed entity, or null if there is no entity with the given id
     * @throws IllegalArgumentException if the given id is null
     */
    @Override
    public E delete(ID id) {
        if (id == null)
            throw new IllegalArgumentException("Id must not be null!");
        return entities.remove(id);
    }

    /**
     * Updates the given entity in the repository.
     *
     * @param entity the entity to be updated, must not be null
     * @return null if the entity is updated successfully,
     *         otherwise returns the entity (if the entity's id does not exist in the repository)
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException      if the entity is not valid according to the validator
     */
    @Override
    public E update(E entity) {
        if (entity == null)
            throw new IllegalArgumentException("Id must not be null!");

        validator.validate(entity);

        if (entities.get(entity.getId()) != null) {
            entities.put(entity.getId(), entity);
            return null;
        }
        return entity;
    }
}