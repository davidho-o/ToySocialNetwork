package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.Validator;

public class FriendshipDBRepository implements Repository<Tuple<Long,Long>, Friendship>{
    private Validator<Friendship> validator;
    private String url;
    private String username;
    private String password;

    public FriendshipDBRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.username = user;
        this.password = password;
    }

    @Override
    public Friendship findOne(Tuple<Long,Long> id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public Friendship delete(Tuple<Long,Long> id) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }
}
