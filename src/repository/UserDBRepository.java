package repository;

import domain.User;
import domain.validators.Validator;

import java.util.Optional;

/**
 * Database repository implementation for managing {@link User} entities
 * using JDBC connection parameters.
 */
public class UserDBRepository implements Repository<Long, User>{
    private Validator<User> validator;
    private String url;
    private String username;
    private String password;

    /**
     * Instantiates a new User database repository with the specified database connection credentials and validator.
     *
     * @param validator the validator used to validate user entities
     * @param url       the database connection URL
     * @param user      the database username
     * @param password  the database password
     */
    public UserDBRepository(Validator<User> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.username = user;
        this.password = password;
    }

    /**
     * Finds a user by their unique identifier.
     *
     * @param id the unique ID of the user to find
     * @return the found {@link User} entity, or {@code null} if no user with the given ID exists
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<User> findOne(Long id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Retrieves all user entities from the database.
     *
     * @return an iterable collection of all {@link User} entities
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Saves a new user entity to the database.
     *
     * @param entity the user entity to be saved
     * @return {@code null} if the entity was saved successfully, or the existing entity if it already exists
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<User> save(User entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Deletes a user by their unique identifier.
     *
     * @param id the unique ID of the user to be deleted
     * @return the deleted {@link User} entity, or {@code null} if no user with the specified ID was found
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<User> delete(Long id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    /**
     * Updates an existing user entity in the database.
     *
     * @param entity the user entity with updated information
     * @return {@code null} if the update was successful, or the entity if it does not exist
     * @throws UnsupportedOperationException because the method is not implemented yet
     */
    @Override
    public Optional<User> update(User entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }
}