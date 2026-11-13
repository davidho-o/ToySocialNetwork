package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.Validator;

import java.util.Optional;

/**
 * Database repository implementation for managing {@link Friendship} entities
 * using JDBC connection parameters and a {@link Tuple} of Long IDs as identifiers.
 */
public class FriendshipDBRepository implements Repository<Tuple<Long,Long>, Friendship>{
    private Validator<Friendship> validator;
    private String url;
    private String username;
    private String password;

    /**
     * Instantiates a new Friendship database repository with the specified database connection credentials and validator.
     *
     * @param validator the validator used to validate friendship entities
     * @param url       the database connection URL
     * @param user      the database username
     * @param password  the database password
     */
    public FriendshipDBRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.username = user;
        this.password = password;
    }

    /**
     * Finds a friendship by its unique identifier (a Tuple of two user IDs).
     *
     * @param id the unique {@link Tuple} identifier of the friendship to find
     * @return the found {@link Friendship} entity, or {@code null} if no friendship with the given ID exists
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<Friendship> findOne(Tuple<Long,Long> id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Retrieves all friendship entities from the database.
     *
     * @return an iterable collection of all {@link Friendship} entities
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Saves a new friendship entity to the database.
     *
     * @param entity the friendship entity to be saved
     * @return {@code null} if the entity was saved successfully, or the existing entity if it already exists
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<Friendship> save(Friendship entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Deletes a friendship by its unique identifier (a Tuple of two user IDs).
     *
     * @param id the unique {@link Tuple} identifier of the friendship to be deleted
     * @return the deleted {@link Friendship} entity, or {@code null} if no friendship with the specified ID was found
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<Friendship> delete(Tuple<Long,Long> id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Updates an existing friendship entity in the database.
     *
     * @param entity the friendship entity with updated information
     * @return {@code null} if the update was successful, or the entity if it does not exist
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<Friendship> update(Friendship entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }
}