package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SocialNetworkService implements Service {

    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public SocialNetworkService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    /*
    USERS
     */

    @Override
    public void addUser(User user) {
        if(userRepo.save(user)!=null){
            throw new ValidationException("User with given ID already exists!");
        }
    }

    @Override
    public User removeUser(Long id) {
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

    /*
        FRIENDSHIPS
    */

    @Override
    public void addFriendship(Long id1, Long id2) {
        User u1 = userRepo.findOne(id1);
        User u2 = userRepo.findOne(id2);

        if (u1 == null || u2 == null) {
            throw new ValidationException("One or both users do not exist!");
        }

        Friendship friendship = new Friendship(id1, id2, LocalDateTime.now());

        if (friendshipRepo.save(friendship) != null) {
            throw new ValidationException("The friendship already exists!");
        }
    }

    @Override
    public void removeFriendship(Long id1, Long id2) {
        Friendship removed = friendshipRepo.delete(new Tuple<>(id1,id2));

        if(removed==null) throw new ValidationException("Friendship does not exist!");
    }

    @Override
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }

    /*
    COMUNITIES
     */
    @Override
    public int numberOfCommunities() {
        return 0;
    }

    @Override
    public Iterable<Iterable<User>> getMostSocialCommunity() {
        return null;
    }

}
