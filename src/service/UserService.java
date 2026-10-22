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
    private final Repository<Long, Friendship> friendshipRepo;

    public UserService(Repository<Long, User> userRepo, Repository<Long, Friendship> friendshipRepo) {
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

        List<Long> toDelete = new ArrayList<>();
        for (Friendship friendship : friendshipRepo.findAll()) {
            Long id1 = friendship.getIdUser1();
            Long id2 = friendship.getIdUser2();

            if (id1.equals(id) || id2.equals(id)) {
                toDelete.add(friendship.getId());
            }
        }

        for (Long idLong : toDelete) {
            friendshipRepo.delete(idLong);
        }

        return user;
    }

    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }
}