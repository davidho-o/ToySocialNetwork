package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.validators.ValidationException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * In-memory implementation of the Repository interface.
 * Stores entities in a HashMap.
 *
 * @param <ID> the type of the entity's unique identifier
 * @param <E>  the type of the entity, extending {@code Entity<ID>}
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {

    protected Validator<E> validator;
    protected Map<ID, E> entities;
    private final Function<Set<ID>, ID> idGenerator;

    /**
     * Constructs a new InMemoryRepository with the specified validator.
     * The entities must come with their own id.
     *
     * @param validator the validator used to validate entities before saving or updating
     */
    public InMemoryRepository(Validator<E> validator) {
        this(validator, null);
    }

    /**
     * Constructs a new InMemoryRepository with the specified validator and id generator.
     *
     * @param validator   the validator used to validate entities before saving or updating
     * @param idGenerator the function that gives a new id, knowing the ids already used,
     *                    or null if the entities must come with their own id
     */
    public InMemoryRepository(Validator<E> validator, Function<Set<ID>, ID> idGenerator) {
        this.validator = validator;
        this.entities = new HashMap<>();
        this.idGenerator = idGenerator;
    }

    /**
     * Gives the next free Long id (the biggest id used so far + 1).
     * Can be used as an id generator for repositories with Long ids.
     *
     * @param ids the ids already used
     * @return the next free id
     */
    public static Long nextLongId(Set<Long> ids) {
        return ids.stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0) + 1;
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
     * If the entity doesn't have an id and the repository has an id generator, the entity receives a new id.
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

        if (entity.getId() == null && idGenerator != null) {
            entity.setId(idGenerator.apply(entities.keySet()));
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