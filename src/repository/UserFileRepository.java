package repository;

import domain.User;
import domain.validators.Validator;

import java.util.List;

public class UserFileRepository extends AbstractFileRepository<Long, User> {

    public UserFileRepository(Validator<User> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    public User extractEntity(List<String> attributes) {
        Long id = Long.parseLong(attributes.get(0));
        String firstName = attributes.get(1);
        String lastName = attributes.get(2);

        return new User(id,firstName, lastName);
    }

    @Override
    public String createEntityAsString(User entity) {
        return entity.getId() + ";" + entity.getFirstName() + ";" + entity.getLastName();
    }
}