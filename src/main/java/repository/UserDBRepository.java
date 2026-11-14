package repository;

import domain.User;
import domain.validators.Validator;

import java.sql.*;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

/**
 * Database repository implementation for managing {@link User} entities
 * using JDBC connection parameters.
 */
public class UserDBRepository implements Repository<Long, User>{
    private final Validator<User> validator;
    private final String url;
    private final String username;
    private final String password;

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
     * Finds a user by their unique identifier in the database
     *
     * @param id the unique ID of the user to find
     * @return the found {@link User} entity, or an Optional.empty() if no user with the given ID exists
     * @throws RepositoryException if it couldn't read from the database
     * @throws IllegalArgumentException if id is null
     */
    @Override
    public Optional<User> findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null!");
        }

        String sql = "SELECT id, first_name,last_name FROM users WHERE id=?";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(extractUser(result));
            }
        }catch (SQLException e){
            throw new RepositoryException("Couldn't load the user from the database ",e);
        }
    }

    /**
     * Retrieves all users from the database, ordered by id.
     *
     * @return an iterable collection of all {@link User} entities
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Iterable<User> findAll() {
        String sql = "SELECT id,first_name,last_name FROM users ORDER BY id";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){

            List<User> users = new ArrayList<>();

            while(resultSet.next()){
                users.add(extractUser(resultSet));
            }

            return users;
        }catch(SQLException e){
            throw new RepositoryException("Could not load users from the database ", e);
        }
    }

    /**
     * Saves a new user entity to the database.
     *
     * @param entity the user entity to be saved
     * @return {@code Optional.empty()} if the user was saved successfully
     * @throws IllegalArgumentException if entity is null
     * @throws domain.validators.ValidationException if the user is not valid
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Optional<User> save(User entity) {
        if(entity==null) throw new IllegalArgumentException("User must not be null!"); // safety net

        validator.validate(entity);

        String sql = "INSERT into users(first_name,last_name) VALUES(?,?) ";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            statement.setString(1,entity.getFirstName());
            statement.setString(2, entity.getLastName());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RepositoryException("The database did not return the generated id");
                }
                entity.setId(keys.getLong("id"));
            }

            return Optional.empty();
        }catch (SQLException e){
            throw new RepositoryException("Couldn't save the user ", e);
        }
    }

    /**
     * Deletes a user by their unique identifier.
     *
     * @param id the unique ID of the user to be deleted
     * @return the deleted {@link User} entity, or Optional.empty() if no user with the specified ID was found
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Optional<User> delete(Long id) {
        if(id==null) throw new IllegalArgumentException("ID must not be null!"); // safety net

        String sql = "DELETE FROM users WHERE id=? RETURNING id, first_name, last_name";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,id);

            try(ResultSet resultSet = statement.executeQuery()){
                if(!resultSet.next()) return Optional.empty();
                User u = extractUser(resultSet);
                return Optional.of(u);
            }

        }catch(SQLException e){
            throw new RepositoryException("Couldn't delete the user ", e);
        }
    }

    /**
     * Updates the first and last name of an existing user in the database.
     *
     * @param entity the user with the new data, must not be null
     * @return {@code Optional.empty()} if the user was updated successfully,
     *         or an {@code Optional} containing the entity if no user with its id exists
     * @throws IllegalArgumentException if entity is null
     * @throws domain.validators.ValidationException if the user is not valid
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Optional<User> update(User entity) {
        if (entity == null) throw new IllegalArgumentException("Entity must not be null!");

        validator.validate(entity);

        if (entity.getId() == null) {
            return Optional.of(entity);   // without id, there s no point in updating the user in the database
        }

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entity.getFirstName());
            statement.setString(2, entity.getLastName());
            statement.setLong(3, entity.getId());

            int updatedRows = statement.executeUpdate();
            if (updatedRows == 0) {
                return Optional.of(entity);
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RepositoryException("Couldn't update the user", e);
        }
    }

    /**
     * Builds a {@link User} from the current row of the given result set.
     *
     * @param resultSet the result set positioned on a valid row
     * @return the user built from the row
     * @throws SQLException if a column cannot be read
     */
    private User extractUser(ResultSet resultSet) throws SQLException{
        Long id = resultSet.getLong("id");
        String firstName = resultSet.getString("first_name");
        String lastName = resultSet.getString("last_name");

        return new User(id,firstName,lastName);
    }
}
