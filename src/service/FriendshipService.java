package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.time.LocalDateTime;

public class FriendshipService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;

    public FriendshipService(Repository<Long, User> userRepo, Repository<Tuple<Long,Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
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
            if ((f.getId().getLeft().equals(id1) && f.getId().getRight().equals(id2)) ||
                    (f.getId().getLeft().equals(id2) && f.getId().getRight().equals(id1))) {
                throw new ValidationException("The friendship already exists!");
            }
        }

        Friendship friendship = new Friendship(id1, id2, LocalDateTime.now());
        friendshipRepo.save(friendship);

    }

    public void removeFriendship(Long id1, Long id2) {
        Friendship toDelete = null;
        for (Friendship f : friendshipRepo.findAll()) {
            if ((f.getId().getLeft().equals(id1) && f.getId().getRight().equals(id2)) ||
                    (f.getId().getLeft().equals(id2) && f.getId().getRight().equals(id1))) {
                toDelete = f;
                break;
            }
        }

        if (toDelete == null) {
            throw new ValidationException("Friendship does not exist!");
        }

        friendshipRepo.delete(toDelete.getId());
    }

    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }
}