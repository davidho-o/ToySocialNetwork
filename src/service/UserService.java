package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.util.ArrayList;
import java.util.List;

public class UserService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public UserService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public void addUser(User user) {
        if (userRepo.save(user) != null) {
            throw new ValidationException("User with given ID already exists!");
        }
    }

    public User removeUser(Long id) {
        User user = userRepo.delete(id);

        if (user == null) {
            return null;
        }

        for (User friend : user.getFriends()) {
            friend.removeFriend(user);
        }

        List<Tuple<Long, Long>> toDelete = new ArrayList<>();
        for (Friendship friendship : friendshipRepo.findAll()) {
            Long id1 = friendship.getId().getLeft();
            Long id2 = friendship.getId().getRight();

            if (id1.equals(id) || id2.equals(id)) {
                toDelete.add(friendship.getId());
            }
        }

        for (Tuple<Long, Long> tuple : toDelete) {
            friendshipRepo.delete(tuple);
        }

        return user;
    }

    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }
}