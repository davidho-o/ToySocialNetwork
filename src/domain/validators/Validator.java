package domain.validators;

/**
 * Generic interface for validating domain entities.
 *
 * @param <E> the type of entity to be validated
 */
public interface Validator<E> {

    /**
     * Validates a given entity based on specific domain rules.
     *
     * @param entity the entity to be validated
     * @throws ValidationException if the entity is invalid according to the defined rules
     */
    void validate(E entity) throws ValidationException;
}