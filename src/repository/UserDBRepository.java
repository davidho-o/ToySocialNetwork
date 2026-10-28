package repository;

import domain.User;
import domain.validators.Validator;

public class UserDBRepository implements Repository<Long, User>{
    private Validator<User> validator;
    private String url;
    private String username;
    private String password;

    public UserDBRepository(Validator<User> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.username = user;
        this.password = password;
    }

    @Override
    public User findOne(Long id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public User save(User entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public User delete(Long id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public User update(User entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

}
