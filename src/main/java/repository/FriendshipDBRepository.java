package repository;

import domain.Friendship;
import domain.Tuple;
import domain.validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
     * @return the found {@link Friendship} entity, or Optional.empty() if no friendship with the given ID exists
     * @throws RepositoryException if it couldn't read from the database
     * @throws IllegalArgumentException if id is null or one of the user's id is null
     */
    @Override
    public Optional<Friendship> findOne(Tuple<Long,Long> id) {
        Tuple<Long, Long> normalized = normalizeId(id);

        String sql = "SELECT id1,id2,friends_from FROM friendships WHERE id1=? AND id2=?";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,normalized.getLeft());
            statement.setLong(2,normalized.getRight());

            try(ResultSet result = statement.executeQuery()){
                if(!result.next()) return Optional.empty();
                return Optional.of(extractFriendship(result));
            }
        }catch(SQLException e){
            throw new RepositoryException("Couldn't load the friendship from the database ",e);
        }
    }

    /**
     * Retrieves all friendship entities from the database.
     *
     * @return an iterable collection of all {@link Friendship} entities
     * @throws RepositoryException if it couldn't read from the database
     */
    @Override
    public Iterable<Friendship> findAll() {
        String sql = "SELECT id1,id2,friends_from FROM friendships ORDER BY id1,id2";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()){

            List<Friendship> friendships = new ArrayList<>();

            while(result.next()){
                friendships.add(extractFriendship(result));
            }

            return friendships;
        }catch(SQLException e){
            throw new RepositoryException("Couldn't load friendships from the database ",e);
        }
    }

    /**
     * Saves a new friendship entity to the database.
     *
     * @param entity the friendship entity to be saved
     * @return Optional.empty() if the entity was saved successfully, or the existing entity if it already exists
     * @throws RepositoryException if the friendship couldn’t be saved in the database
     * @throws IllegalArgumentException if entity is null or id is null or one of the user's id is null
     */
    @Override
    public Optional<Friendship> save(Friendship entity) {
        if(entity == null) throw new IllegalArgumentException("The friendship given cannot be null!");

        Tuple<Long,Long> normalized = normalizeId(entity.getId());

        String sql = "INSERT INTO friendships (id1,id2) VALUES(?,?) ON CONFLICT DO NOTHING";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,normalized.getLeft());
            statement.setLong(2,normalized.getRight());

            int insertedRows = statement.executeUpdate();

            if(insertedRows==1) return Optional.empty();

            return findOne(entity.getId());
        }catch (SQLException e){
            throw new RepositoryException("Couldn't save friendship in the database ", e);
        }
    }

    /**
     * Deletes a friendship by its unique identifier (a Tuple of two user IDs).
     *
     * @param id the unique {@link Tuple} identifier of the friendship to be deleted
     * @return the deleted {@link Friendship} entity, or Optional.empty() if no friendship with the specified ID was found
     * @throws RepositoryException if the friendship couldn't be deleted from the database
     * @throws IllegalArgumentException if id is null or one of the user's id is null
     */
    @Override
    public Optional<Friendship> delete(Tuple<Long,Long> id) {
        Tuple<Long,Long> normalized = normalizeId(id);

        String sql = "DELETE FROM friendships WHERE id1=? AND id2=? RETURNING id1,id2,friends_from";

        try(Connection connection = DriverManager.getConnection(url,username,password);
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setLong(1,normalized.getLeft());
            statement.setLong(2,normalized.getRight());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(extractFriendship(result));
            }
        }catch(SQLException e){
            throw new RepositoryException("Couldn't delete the friendship from the database ", e);
        }
    }

    /**
     * Updates an existing friendship entity in the database.
     * Only the date the friendship started ({@code friends_from}) can be changed,
     * because the two user ids form the primary key.
     *
     * @param entity the friendship entity with updated information
     * @return Optional.empty() if the update was successful, or the entity if no friendship with its id exists
     * @throws IllegalArgumentException if entity is null, its id is invalid or its date is null
     * @throws RepositoryException if the friendship couldn't be updated in the database
     */
    @Override
    public Optional<Friendship> update(Friendship entity) {
        if (entity == null) throw new IllegalArgumentException("The friendship given cannot be null!");

        Tuple<Long, Long> normalized = normalizeId(entity.getId());

        if (entity.getDate() == null)
            throw new IllegalArgumentException("The friendship date cannot be null!");

        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
            statement.setLong(2, normalized.getLeft());
            statement.setLong(3, normalized.getRight());

            int updatedRows = statement.executeUpdate();

            if (updatedRows == 0) return Optional.of(entity);
            return Optional.empty();
        } catch (SQLException e) {
            throw new RepositoryException("Couldn't update the friendship in the database", e);
        }
    }
    /**
     * Builds a {@link Friendship} from the current row of the given result set.
     *
     * @param resultSet the result set positioned on a valid row
     * @return the friendship built from the row
     * @throws SQLException if a column cannot be read
     */
    private Friendship extractFriendship(ResultSet resultSet) throws SQLException {
        Long id1 = resultSet.getLong("id1");
        Long id2 = resultSet.getLong("id2");

        LocalDateTime time = resultSet.getTimestamp("friends_from").toLocalDateTime();

        return new Friendship(id1,id2,time);
    }

    /**
     * Validates a friendship id and returns it normalized, so that the smaller user id comes first
     * (the database only stores friendships with id1 < id2).
     *
     * @param id the friendship id to validate
     * @return a new {@link Tuple} with the smaller id on the left and the bigger id on the right
     * @throws IllegalArgumentException if id is null or one of the user ids is null
     */
    private Tuple<Long, Long> normalizeId(Tuple<Long, Long> id) {
        if (id == null) throw new IllegalArgumentException("Friendship's ID cannot be null!");

        Long id1 = id.getLeft();
        Long id2 = id.getRight();

        if (id1 == null || id2 == null)
            throw new IllegalArgumentException("One or both ids in the friendship is null! Operation denied.");

        return new Tuple<>(Math.min(id1, id2), Math.max(id1, id2));
    }
}