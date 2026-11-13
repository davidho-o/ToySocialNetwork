package repository;

import domain.Friendship;
import domain.Tuple;
import domain.validators.Validator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * File repository implementation for managing {@link Friendship} entities.
 * Extends {@link AbstractFileRepository} using a {@link Tuple} of Long IDs as the entity identifier.
 */
public class FriendshipFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Friendship> {

    /**
     * Instantiates a new Friendship file repository.
     *
     * @param validator the validator used to validate friendship entities
     * @param fileName  the path to the file containing friendship records
     */
    public FriendshipFileRepository(Validator<Friendship> validator, String fileName) {
        super(validator, fileName);
    }

    /**
     * Extracts a {@link Friendship} entity from a list of string attributes.
     *
     * @param attributes a list of strings containing the entity attributes (id1, id2, and date)
     * @return the extracted {@link Friendship} entity
     * @throws NumberFormatException    if the ID strings cannot be parsed to Long
     * @throws java.time.format.DateTimeParseException if the date string cannot be parsed to LocalDateTime
     * @throws IndexOutOfBoundsException if the attributes list has fewer than 3 elements
     */
    @Override
    public Friendship extractEntity(List<String> attributes) {
        Long id1 = Long.parseLong(attributes.get(0));
        Long id2 = Long.parseLong(attributes.get(1));
        LocalDateTime date = LocalDateTime.parse(attributes.get(2));
        return new Friendship(id1, id2, date);
    }

    /**
     * Converts a {@link Friendship} entity into a semicolon-separated string format for file storage.
     *
     * @param entity the friendship entity to be converted
     * @return a string containing the serialized attributes (left ID, right ID, and date) separated by semicolons
     */
    @Override
    public String createEntityAsString(Friendship entity) {
        return entity.getId().getLeft() + ";" +
                entity.getId().getRight() + ";" +
                entity.getDate().toString();
    }
}