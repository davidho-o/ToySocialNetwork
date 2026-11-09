package repository;

import domain.Entity;
import domain.validators.ValidationException;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public interface Repository<ID, E extends Entity<ID>> {
    /**
     * Finds and returns an entity wrapped in an Optional based on its ID.
     *
     * @param id the id of the entity to be returned, must not be null
     * @return an {@code Optional} containing the entity if found, or {@code Optional.empty()} if no entity has the given id
     * @throws IllegalArgumentException if id is null
     */
    Optional<E> findOne(ID id);

    /**
     * Return all entities
     *
     * @return an Iterable containing all entities
     */
    Iterable<E> findAll();

    /**
     * Saves the given entity.
     *
     * @param entity the entity to save, must not be null
     * @return {@code Optional.empty()} if the entity was successfully saved,
     * or an {@code Optional} containing the entity if an entity with the same id already exists
     * @throws ValidationException if the entity is not valid
     * @throws IllegalArgumentException if the given entity is null
     */
    Optional<E> save(E entity);

    /**
     * Removes the entity with the specified id.
     *
     * @param id the id of the entity to remove, must not be null
     * @return an {@code Optional} containing the removed entity, or {@code Optional.empty()} if no entity has the given id
     *@throws IllegalArgumentException if id is null
     */
    Optional<E> delete(ID id);

    /**
     * Updates the given entity.
     *
     * @param entity the entity to update, must not be null
     * @return {@code Optional.empty()} if the entity was updated successfully,
     *      or an {@code Optional} containing the entity if the entity's id does not exist
     * @throws IllegalArgumentException if the given entity is null.
     * @throws ValidationException if the entity is not valid.
     */
    Optional<E> update(E entity);

    /**
    *  Filters all entities based on a given predicate.
    *
    * @param filter the predicate given to filter the entities, must not be null
    * @return a List of entities that satisfy the predicate
    * @throws IllegalArgumentException if filter is null
    *
     */
    default List<E> findAll(Predicate<E> filter) {
        if (filter == null) {
            throw new IllegalArgumentException("Filter must not be null!");
        }
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(filter)
                .collect(Collectors.toList());
    }
}