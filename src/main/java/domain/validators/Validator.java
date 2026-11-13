package domain.validators;

/**
 * Generic interface for validating domain entities.
 *
 * @param <E> the type of entity to be validated
 */
@FunctionalInterface
public interface Validator<E> {

    /**
     * Validates a given entity based on specific domain rules.
     *
     * @param entity the entity to be validated
     * @throws ValidationException if the entity is invalid according to the defined rules
     */
    void validate(E entity) throws ValidationException;

    /**
     * Returns a composed validator that performs, in sequence, this validation
     * followed by the {@code other} validation.
     *
     * @param other the other validator to be executed after this one, must not be null
     * @return a composed {@code Validator}
     * @throws IllegalArgumentException if {@code other} is null
     */
    default Validator<E> andThen(Validator<E> other){
        if (other == null) {
            throw new IllegalArgumentException("The other validator must not be null!");
        }
        return entity -> {
            this.validate(entity);
            other.validate(entity);
        };
    }
}