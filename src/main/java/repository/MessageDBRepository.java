package repository;

import domain.Message;
import domain.validators.MessageValidator;
import domain.validators.Validator;

import java.util.Optional;

public class MessageDBRepository implements Repository<Long, Message>{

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
        return Optional.empty();
    }

    @Override
    public Optional<Message> delete(Long aLong) {
        return Optional.empty();
    }

    @Override
    public Optional<Message> update(Message entity) {
        return Optional.empty();
    }
}
