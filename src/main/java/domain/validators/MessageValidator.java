package domain.validators;

import domain.Message;

public class MessageValidator implements Validator<Message>{

    public MessageValidator() {
    }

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
