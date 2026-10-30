package domain.validators;

import domain.User;

/**
 * Validator implementation for User entities.
 * Ensures a user has a valid, positive ID and non-empty, properly capitalized first and last names.
 */
public class UserValidator implements Validator<User> {

    /**
     * Validates a given User entity according to domain validation rules.
     * Accumulates all validation error messages into a single exception.
     *
     * @param user the User entity to be validated
     * @throws ValidationException if the user's ID is null or less than/equal to zero,
     *                             or if the first name or last name is invalid
     */
    @Override
    public void validate(User user) throws ValidationException {
        String message = "";
        if (user.getId() == null) {
            message += "Id cannot be null!\n";
        } else if (user.getId() <= 0) {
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
     * A name is considered invalid if it is null, empty, or does not start with a capital letter
     * followed only by alphabetic characters.
     *
     * @param name the name string to check
     * @return true if the name is invalid, false otherwise
     */
    private boolean isNameInvalid(String name) {
        return name == null || name.trim().isEmpty() || !name.matches("^[A-Z][a-zA-Z]*$");
    }
}