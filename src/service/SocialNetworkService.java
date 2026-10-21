package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.io.Serializable;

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

    @Override
    public void addUser(User user) {
        userRepo.save(user);
    }

    @Override
    public User removeUser(Long id) {
        return null;
    }

    @Override
    public Iterable<User> getAllUsers() {
        return null;
    }
}
