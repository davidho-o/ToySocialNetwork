package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.validators.ValidationException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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
     * @return an Optional containing the entity with the specified id,
     *          or Optional.empty()
     * @throws IllegalArgumentException if the given id is null
     */
    @Override
    public Optional<E> findOne(ID id) {
        if (id == null)
            throw new IllegalArgumentException("Id must not be null!");
        return Optional.ofNullable(entities.get(id));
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
     * @return an Optional containing the entity if the entity already exists
     *         or an Optional.empty() if the saving was done successfully
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException      if the entity is not valid according to the validator
     */
    @Override
    public Optional<E> save(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must be not null!");
        }

        validator.validate(entity);

        if (entities.get(entity.getId()) != null) {
            return Optional.of(entity); // the entity already exists
        }

        entities.put(entity.getId(), entity);
        return Optional.empty(); // the entity was saved successfully
    }

    /**
     * Removes the entity with the specified id from the repository.
     *
     * @param id the id of the entity to be removed, must not be null
     * @return an Optional containing the removed entity
     *         or Optional.empty() if the entity doesn't exist
     * @throws IllegalArgumentException if the given id is null
     */
    @Override
    public Optional<E> delete(ID id) {
        if (id == null)
            throw new IllegalArgumentException("Id must not be null!");
        return Optional.ofNullable(entities.remove(id));
    }

    /**
     * Updates the given entity in the repository.
     *
     * @param entity the entity to be updated, must not be null
     * @return Optional.empty() if the entity is updated successfully,
     *         otherwise returns an Optional containing the entity (if the entity's id does not exist in the repository)
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException      if the entity is not valid according to the validator
     */
    @Override
    public Optional<E> update(E entity) {
        if (entity == null)
            throw new IllegalArgumentException("Id must not be null!");

        validator.validate(entity);

        if (entities.get(entity.getId()) != null) {
            entities.put(entity.getId(), entity);
            return Optional.empty();
        }
        return Optional.of(entity);
    }
}