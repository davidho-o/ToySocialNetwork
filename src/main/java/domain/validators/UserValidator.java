package domain.validators;

import domain.User;

/**
 * Validator implementation for User entities.
 * Ensures a user has non-empty, properly capitalized first and last names
 * and, if the user already has an ID, that the ID is positive.
 */
public class UserValidator implements Validator<User> {

    /**
     * Validates a given User entity according to domain validation rules.
     * Accumulates all validation error messages into a single exception.
     *
     * @param user the User entity to be validated
     * @throws ValidationException if the user's ID is less than/equal to zero,
     *                             or if the first name or last name is invalid
     */
    @Override
    public void validate(User user) throws ValidationException {
        String message = "";

        if (user.getId() != null && user.getId() <= 0) {
            message += "Id cannot be negative or egual to zero!\n";
        }

        if (isNameInvalid(user.getFirstName()) || isNameInvalid(user.getLastName())) {
            message += "The user's first name or last name is invalid!\n";
        }

        if (!message.isEmpty()) {
            throw new ValidationException(message);
        }
    }

    /**
     * Helper method to check if a name string is invalid.
     * A valid name has one or more parts separated by a single hyphen or space;
     * every part starts with a capital letter followed only by letters
     * (for example "Ana", "Ana-Maria" or "Van Dyke").
     *
     * @param name the name string to check
     * @return true if the name is invalid, false otherwise
     */
    private boolean isNameInvalid(String name) {
        return name == null || name.trim().isEmpty() || !name.matches("^[A-Z][a-zA-Z]*([- ][A-Z][a-zA-Z]*)*$");
    }
}