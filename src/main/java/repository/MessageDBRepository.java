package repository;

import domain.Message;
import domain.User;
import domain.validators.MessageValidator;
import domain.validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class MessageDBRepository implements Repository<Long, Message>, MessageRepository{

    private final Validator<Message> validator;
    private final String url;
    private final String usernameDB;
    private final String passwordDB;

    private static final String SELECT = """
        SELECT m.id, m.text, m.date,
               f.id AS from_id, f.first_name AS from_first_name, f.last_name AS from_last_name,
               t.id AS to_id, t.first_name AS to_first_name, t.last_name AS to_last_name,
               r.id AS reply_id, r.text AS reply_text, r.date AS reply_date,
               rf.id AS reply_from_id, rf.first_name AS reply_from_first_name,
               rf.last_name AS reply_from_last_name
        FROM messages m
        JOIN users f ON f.id = m.from_id
        JOIN message_recipients mr ON mr.message_id = m.id
        JOIN users t ON t.id = mr.to_id
        LEFT JOIN messages r ON r.id = m.reply_to
        LEFT JOIN users rf ON rf.id = r.from_id
        """;

    public MessageDBRepository(Validator<Message> validator, String url, String usernameDB, String passwordDB) {
        this.validator = validator;
        this.url = url;
        this.usernameDB = usernameDB;
        this.passwordDB = passwordDB;
    }

    @Override
    public Optional<Message> findOne(Long aLong) {
        return Optional.empty();
    }

    @Override
    public Iterable<Message> findAll() {
        return null;
    }

    @Override
    public Optional<Message> save(Message entity) {
        if (entity == null) throw new IllegalArgumentException("The message must not be null!");
        validator.validate(entity);

        String messageSql = "INSERT INTO messages (from_id, text, reply_to) VALUES (?, ?, ?) RETURNING id, date";
        String recipientSql = "INSERT INTO message_recipients (message_id, to_id) VALUES (?, ?)";

        try (Connection connection = DriverManager.getConnection(url, usernameDB, passwordDB)) {
            connection.setAutoCommit(false);
            try (PreparedStatement messageStatement = connection.prepareStatement(messageSql);
                 PreparedStatement recipientStatement = connection.prepareStatement(recipientSql)) {

                messageStatement.setLong(1, entity.getFrom().getId());
                messageStatement.setString(2, entity.getText());
                if (entity.getReply() == null) {
                    messageStatement.setNull(3, Types.BIGINT);
                } else {
                    messageStatement.setLong(3, entity.getReply().getId());
                }

                long id;
                LocalDateTime date;
                try (ResultSet resultSet = messageStatement.executeQuery()) {
                    resultSet.next();
                    id = resultSet.getLong("id");
                    date = resultSet.getTimestamp("date").toLocalDateTime();
                }

                for (User recipient : entity.getTo()) {
                    recipientStatement.setLong(1, id);
                    recipientStatement.setLong(2, recipient.getId());
                    recipientStatement.addBatch();
                }
                recipientStatement.executeBatch();

                connection.commit();
                entity.setId(id);
                entity.setDate(date);
                return Optional.empty();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw RepositoryException.fromSQLException("save the message", e);
        }
    }

    @Override
    public Optional<Message> delete(Long aLong) {
        return Optional.empty();
    }

    @Override
    public Optional<Message> update(Message entity) {
        return Optional.empty();
    }

    @Override
    public List<Message> findConversation(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) throw new IllegalArgumentException("IDs must not be null!");

        String sql = SELECT + """
            WHERE (m.from_id = ? AND EXISTS (SELECT 1 FROM message_recipients x
                                             WHERE x.message_id = m.id AND x.to_id = ?))
               OR (m.from_id = ? AND EXISTS (SELECT 1 FROM message_recipients x
                                             WHERE x.message_id = m.id AND x.to_id = ?))
            ORDER BY m.date, m.id
            """;

        try (Connection connection = DriverManager.getConnection(url, usernameDB, passwordDB);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId1);
            statement.setLong(2, userId2);
            statement.setLong(3, userId2);
            statement.setLong(4, userId1);

            try (ResultSet resultSet = statement.executeQuery()) {
                return extractMessages(resultSet);
            }
        } catch (SQLException e) {
            throw RepositoryException.fromSQLException("load the conversation", e);
        }
    }

    public List<Message> extractMessages(ResultSet resultSet) throws SQLException{
        Map<Long, Message> messages = new LinkedHashMap<>();

        while (resultSet.next()) {
            Long id = resultSet.getLong("id");
            Message message = messages.get(id);
            if (message == null) {
                message = new Message(id, extractUser(resultSet, "from"), new ArrayList<>(),
                        resultSet.getString("text"),
                        resultSet.getTimestamp("date").toLocalDateTime(),
                        extractReply(resultSet));
                messages.put(id, message);
            }
            message.getTo().add(extractUser(resultSet, "to"));
        }

        return new ArrayList<>(messages.values());
    }

    private Message extractReply(ResultSet resultSet) throws SQLException {
        long id = resultSet.getLong("reply_id");
        if (resultSet.wasNull()) return null;
        return new Message(id, extractUser(resultSet, "reply_from"), List.of(),
                resultSet.getString("reply_text"),
                resultSet.getTimestamp("reply_date").toLocalDateTime(), null);
    }

    private User extractUser(ResultSet resultSet, String prefix) throws SQLException {
        return new User(resultSet.getLong(prefix + "_id"),
                resultSet.getString(prefix + "_first_name"),
                resultSet.getString(prefix + "_last_name"));
    }
}
