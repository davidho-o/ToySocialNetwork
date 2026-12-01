package domain.validators;

import domain.FriendRequest;

/**
 * Validator for {@link FriendRequest} entities, used by the friend request repositories before saving or updating.
 * It checks only the request itself (both users and the status are given, the users are different);
 * the rules that need other data, such as "the users are not friends yet", are checked by the service.
 */
public class FriendRequestValidator implements Validator<FriendRequest>{

    /**
     * Creates the validator. It has no state, so one object can validate any number of requests.
     */
    public FriendRequestValidator() {
    }

    /**
     * Validates a friend request and collects all the problems in a single exception.
     *
     * @param entity the friend request to validate
     * @throws ValidationException if the request is null, a user ID is null,
     *                             the sender and the receiver are the same user, or the status is null
     */
    @Override
    public void validate(FriendRequest entity) throws ValidationException {
        if (entity == null) {
            throw new ValidationException("Friend request cannot be null!");
        }

        String message = "";

        if (entity.getFrom() == null || entity.getTo() == null) {
            message += "The users of a friend request cannot be null!\n";
        } else if (entity.getFrom().equals(entity.getTo())) {
            message += "A user cannot send a friend request to themselves!\n";
        }

        if (entity.getStatus() == null) {
            message += "The status of a friend request cannot be null!\n";
        }

        if (!message.isEmpty()) {
            throw new ValidationException(message);
        }
    }
}
