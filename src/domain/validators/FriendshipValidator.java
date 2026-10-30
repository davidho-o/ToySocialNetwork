package domain.validators;

import domain.Friendship;

/**
 * Validator implementation for Friendship entities.
 * Ensures that a friendship entity, its compound ID (Tuple), and user IDs are non-null and valid,
 * and prevents a user from creating a friendship with themselves.
 */
public class FriendshipValidator implements Validator<Friendship> {

    /**
     * Validates a given Friendship entity based on domain business rules.
     * Checks if the entity, its compound ID, or user IDs are null, if user IDs are negative,
     * or if a user attempts to be friends with themselves.
     *
     * @param entity the Friendship entity to be validated
     * @throws ValidationException if the friendship entity or its ID is null,
     *                             if any user ID is null or negative,
     *                             or if a user attempts to be friends with themselves
     */
    @Override
    public void validate(Friendship entity) throws ValidationException {
        String message = "";

        if (entity == null) {
            message += "Friendship cannot be null!\n";
        }

        if (entity != null && entity.getId() == null) {
            message += "Friendship's ID cannot be null!\n";
        } else if (entity != null) {
            Long id1 = entity.getId().getLeft();
            Long id2 = entity.getId().getRight();

            if (id1 == null || id2 == null) {
                message += "Users ID cannot be null!\n";
            } else {
                if (id1 < 0 || id2 < 0) {
                    message += "Users ID cannot be negative numbers!\n";
                }
                if (id1.equals(id2)) {
                    message += "A user cannot be friends with themselves!\n";
                }
            }
        }

        if (!message.isEmpty()) {
            throw new ValidationException(message);
        }
    }
}