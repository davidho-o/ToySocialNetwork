package service;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.time.LocalDateTime;

public class FriendshipService {
    private final Repository<Long, User> userRepo;
    private final Repository<Long, Friendship> friendshipRepo;

    public FriendshipService(Repository<Long, User> userRepo, Repository<Long, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        syncFriends();
    }

    public void syncFriends() {
        Iterable<Friendship> friendships = friendshipRepo.findAll();

        for (Friendship friendship : friendships) {
            Long u1 = friendship.getIdUser1();
            Long u2 = friendship.getIdUser2();

            User firstUser = userRepo.findOne(u1);
            User secondUser = userRepo.findOne(u2);

            if (firstUser != null && secondUser != null) {
                if (!firstUser.getFriends().contains(secondUser)) firstUser.addFriend(secondUser);
                if (!secondUser.getFriends().contains(firstUser)) secondUser.addFriend(firstUser);
            }
        }
    }

    public void addFriendship(Long id1, Long id2) {
        User u1 = userRepo.findOne(id1);
        User u2 = userRepo.findOne(id2);

        if (u1 == null || u2 == null) {
            throw new ValidationException("One or both users do not exist!");
        }

        if (id1.equals(id2)) {
            throw new ValidationException("A user cannot be friends with themselves!");
        }

        for (Friendship f : friendshipRepo.findAll()) {
            if ((f.getIdUser1().equals(id1) && f.getIdUser2().equals(id2)) ||
                    (f.getIdUser1().equals(id2) && f.getIdUser2().equals(id1))) {
                throw new ValidationException("The friendship already exists!");
            }
        }

        Long maxId = 0L;
        for (Friendship f : friendshipRepo.findAll()) {
            if (f.getId() > maxId) {
                maxId = f.getId();
            }
        }

        Friendship friendship = new Friendship(maxId + 1, id1, id2, LocalDateTime.now());
        friendshipRepo.save(friendship);

        if (!u1.getFriends().contains(u2)) u1.addFriend(u2);
        if (!u2.getFriends().contains(u1)) u2.addFriend(u1);
    }

    public void removeFriendship(Long id1, Long id2) {
        Friendship toDelete = null;
        for (Friendship f : friendshipRepo.findAll()) {
            if ((f.getIdUser1().equals(id1) && f.getIdUser2().equals(id2)) ||
                    (f.getIdUser1().equals(id2) && f.getIdUser2().equals(id1))) {
                toDelete = f;
                break;
            }
        }

        if (toDelete == null) {
            throw new ValidationException("Friendship does not exist!");
        }

        friendshipRepo.delete(toDelete.getId());

        User u1 = userRepo.findOne(id1);
        User u2 = userRepo.findOne(id2);

        if (u1 != null && u2 != null) {
            u1.removeFriend(u2);
            u2.removeFriend(u1);
        }
    }

    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }
}