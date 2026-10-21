package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SocialNetworkService implements Service {

    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public SocialNetworkService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    @Override
    public int numberOfCommunities() {
        return 0;
    }

    @Override
    public Iterable<Iterable<User>> getMostSocialCommunity() {
        return null;
    }

    @Override
    public void addFriendship(Long id1, Long id2) {

    }

    @Override
    public void removeFriendship(Long id1, Long id2) {

    }

    @Override
    public Iterable<Friendship> getAllFriendships() {
        return null;
    }

    /*
    USERS
     */

    @Override
    public void addUser(User user) {
        userRepo.save(user);
    }

    @Override
    public User removeUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null!");
        }

        User user = userRepo.delete(id);

        if (user != null) {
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
        }

        return user;
    }

    @Override
    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }
}
