package domain.validators;

import domain.Message;

/**
 * Validator for {@link Message} entities, used by the message repository before saving.
 * It checks only that the message has a sender and at least one receiver; the rules about the text,
 * the friendships and the replies are checked by the service.
 */
public class MessageValidator implements Validator<Message>{

    /**
     * Creates the validator. It has no state, so one object can validate any number of messages.
     */
    public MessageValidator() {
    }

    /**
     * Validates a message and collects all the problems in a single exception.
     *
     * @param entity the message to validate
     * @throws ValidationException if the message is null, or it has no sender or no receivers
     */
    @Override
    public void validate(Message entity) throws ValidationException {
        if (entity == null) {
            throw new ValidationException("Friend request cannot be null!");
        }

        String message = "";

        if(entity.getFrom() == null) message += "The message does not have a sender.";

        if(entity.getTo() == null || entity.getTo().isEmpty()) message += "The message does not have any viable receivers.";

        if (!message.isEmpty()) {
            throw new ValidationException(message);
        }
    }
}
