package domain.validators;

import domain.User;

public class UserValidator implements Validator<User>{
    @Override
    public void validate(User user) throws ValidationException {
        String message = "";
        if(user.getId() == null){
            message += "Id cannot be null!\n";
        }else if(user.getId() <= 0){
            message += "Id cannot be negative or egual to zero!\n";
        }

        if(isNameInvalid(user.getFirstName()) || isNameInvalid(user.getLastName())){
            message += "The user's first name or last name is invalid!\n";
        }

        if(!message.isEmpty()){
            throw new ValidationException(message);
        }
    }

    private boolean isNameInvalid(String name) {
        return name == null || name.trim().isEmpty() || !name.matches("^[A-Z][a-zA-Z]*$");
    }
}
