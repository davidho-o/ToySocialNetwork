package repository;

import domain.User;
import domain.validators.Validator;

import java.util.List;

/**
 * File repository implementation for managing {@link User} entities.
 * Extends {@link AbstractFileRepository} using a {@link Long} ID as the entity identifier.
 */
public class UserFileRepository extends AbstractFileRepository<Long, User> {

    /**
     * Instantiates a new User file repository.
     *
     * @param validator the validator used to validate user entities
     * @param fileName  the path to the file containing user records
     */
    public UserFileRepository(Validator<User> validator, String fileName) {
        super(validator, fileName, InMemoryRepository::nextLongId);
    }

    /**
     * Extracts a {@link User} entity from a list of string attributes.
     *
     * @param attributes a list of strings containing the entity attributes (id, first name, and last name)
     * @return the extracted {@link User} entity
     * @throws NumberFormatException    if the ID string cannot be parsed to Long
     * @throws IndexOutOfBoundsException if the attributes list has fewer than 3 elements
     */
    @Override
    public User extractEntity(List<String> attributes) {
        Long id = Long.parseLong(attributes.get(0));
        String firstName = attributes.get(1);
        String lastName = attributes.get(2);

        return new User(id, firstName, lastName);
    }

    /**
     * Converts a {@link User} entity into a semicolon-separated string format for file storage.
     *
     * @param entity the user entity to be converted
     * @return a string containing the serialized attributes (ID, first name, and last name) separated by semicolons
     */
    @Override
    public String createEntityAsString(User entity) {
        return entity.getId() + ";" + entity.getFirstName() + ";" + entity.getLastName();
    }
}