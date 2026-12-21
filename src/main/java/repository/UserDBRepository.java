package repository;

import domain.User;
import domain.validators.Validator;
import utils.paging.Page;
import utils.paging.Pageable;

import java.sql.*;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

/**
 * Database repository implementation for managing {@link User} entities
 * using JDBC connection parameters.
 */
public class UserDBRepository implements UserRepository{
    private final Validator<User> validator;
    private final String url;
    private final String userDB;
    private final String passwordDB;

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
        this.userDB = user;
        this.passwordDB = password;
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

        String sql = "SELECT id, first_name,last_name,username FROM users WHERE id=?";

        try(Connection connection = DriverManager.getConnection(url,userDB,passwordDB);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(extractUser(result, false));
            }
        }catch (SQLException e){
            throw RepositoryException.fromSQLException("load the user", e);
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
        String sql = "SELECT id,first_name,last_name, username FROM users ORDER BY id";

        try(Connection connection = DriverManager.getConnection(url,userDB,passwordDB);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){

            List<User> users = new ArrayList<>();

            while(resultSet.next()){
                users.add(extractUser(resultSet, false));
            }

            return users;
        }catch(SQLException e){
            throw RepositoryException.fromSQLException("load users", e);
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

        String sql = "INSERT into users(first_name,last_name,username,password) VALUES(?,?,?,?) ";

        try(Connection connection = DriverManager.getConnection(url,userDB,passwordDB);
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            statement.setString(1,entity.getFirstName());
            statement.setString(2,entity.getLastName());
            statement.setString(3,entity.getUsername());
            statement.setString(4,entity.getPassword());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RepositoryException("The database did not return the generated id");
                }
                entity.setId(keys.getLong("id"));
            }

            return Optional.empty();
        }catch (SQLException e){
            throw RepositoryException.fromSQLException("save the user", e);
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

        String sql = "DELETE FROM users WHERE id=? RETURNING id, first_name, last_name, username";

        try(Connection connection = DriverManager.getConnection(url,userDB,passwordDB);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,id);

            try(ResultSet resultSet = statement.executeQuery()){
                if(!resultSet.next()) return Optional.empty();
                User u = extractUser(resultSet, false);
                return Optional.of(u);
            }

        }catch(SQLException e){
            throw RepositoryException.fromSQLException("delete the user", e);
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

        try (Connection connection = DriverManager.getConnection(url, userDB, passwordDB);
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
            throw RepositoryException.fromSQLException("update the user", e);
        }
    }

    /**
     * Builds a {@link User} from the current row of the given result set.
     *
     * @param resultSet the result set positioned on a valid row
     * @param withPassword true to also read the password hash (only for login), false to leave it null
     * @return the user built from the row
     * @throws SQLException if a column cannot be read
     */
    private User extractUser(ResultSet resultSet, boolean withPassword) throws SQLException{
        Long id = resultSet.getLong("id");
        String firstName = resultSet.getString("first_name");
        String lastName = resultSet.getString("last_name");
        String username = resultSet.getString("username");
        String password = withPassword ? resultSet.getString("password") : null;

        return new User(id, firstName, lastName, username, password);
    }

    /**
     * Counts all the users in the database, using an already open connection.
     * The connection is not closed by this method.
     *
     * @param connection the open connection the query runs on
     * @return the total number of users, 0 if there are none
     * @throws SQLException if the query fails
     */
    private int count(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()
        ) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    /**
     * Loads only the users on the requested page, ordered by id, using an already open connection.
     * The page is cut in SQL with LIMIT and OFFSET, where the offset is pageNumber * pageSize.
     * The connection is not closed by this method.
     *
     * @param connection the open connection the query runs on
     * @param pageable   the requested page number and page size
     * @return the users on the requested page, an empty list if the page is after the last one
     * @throws SQLException if the query fails
     */
    private List<User> findAllOnPage(Connection connection, Pageable pageable) throws SQLException{
        String sql = "SELECT id, first_name, last_name, username FROM users ORDER BY id LIMIT ? OFFSET ?";

        try(PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1,pageable.getPageSize());
            statement.setInt(2,pageable.getPageNumber() * pageable.getPageSize());

            List<User> users = new ArrayList<>();

            ResultSet resultSet = statement.executeQuery();

            while(resultSet.next()){
                users.add(extractUser(resultSet, false));
            }

            return users;
        }
    }

    /**
     * Returns the users on the requested page, ordered by id, together with the total number of users.
     * Both queries run on the same database connection.
     * A page after the last one is returned as an empty page.
     *
     * @param pageable the requested page number and page size, must not be null
     * @return a {@link Page} with the users on the requested page and the total number of users
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Page<User> findAllOnPage(Pageable pageable) {
        if(pageable == null) throw new IllegalArgumentException("Pageable cannot be null!");

        try(Connection connection = DriverManager.getConnection(url,userDB,passwordDB)){
            int total = count(connection);

            List<User> users = findAllOnPage(connection, pageable);

            return new Page<>(users, total);
        } catch (SQLException e) {
            throw RepositoryException.fromSQLException("load the page of users", e);
        }
    }

    /**
     * Finds the user with the given username in the database, with a single SELECT on the unique username column.
     * This is the only query that also reads the password hash, because it is needed only to log in.
     *
     * @param username the username to look for, must not be null
     *
     * @return the user, with its password hash, or an empty Optional if no user has this username
     * @throws IllegalArgumentException if username is null
     * @throws RepositoryException      if the database cannot be accessed
     */
    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username must not be null!");
        }

        String sql = "SELECT id, first_name, last_name, username, password FROM users WHERE username = ?";

        try (Connection connection = DriverManager.getConnection(url, userDB, passwordDB);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(extractUser(result, true));
            }
        } catch (SQLException e) {
            throw RepositoryException.fromSQLException("load the user by username", e);
        }
    }
}
