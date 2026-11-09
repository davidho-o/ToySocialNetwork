package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.time.LocalDateTime;

/**
 * Service class responsible for managing friendship business logic,
 * including adding, removing, and retrieving friendships between users.
 */
public class FriendshipService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;

    /**
     * Instantiates a new Friendship service.
     *
     * @param userRepo       the repository for managing users
     * @param friendshipRepo the repository for managing friendships
     */
    public FriendshipService(Repository<Long, User> userRepo, Repository<Tuple<Long,Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    /**
     * Creates and saves a new friendship between two users identified by their IDs.
     *
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws ValidationException if one or both users do not exist, if a user tries to be friends with themselves,
     *                             or if the friendship already exists
     */
    public void addFriendship(Long id1, Long id2) {
        if(id1 == null || id2 == null){
            throw new IllegalArgumentException("IDs cannot be null!");
        }

        if (id1.equals(id2)) {
            throw new ValidationException("A user cannot be friends with themselves!");
        }

        userRepo.findOne(id1).orElseThrow(() -> new ValidationException("User with ID " + id1 + " does not exist!"));
        userRepo.findOne(id2).orElseThrow(() -> new ValidationException("User with ID " + id2 + " does not exist!"));

        Friendship friendship = new Friendship(id1, id2, LocalDateTime.now());

        friendshipRepo.save(friendship).ifPresent(_->{
            throw new ValidationException("The friendship already exists!");
        });
    }

    /**
     * Removes an existing friendship between two users identified by their IDs.
     *
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws ValidationException if the friendship between the two users does not exist
     */
    public void removeFriendship(Long id1, Long id2) {
        if(id1 == null || id2 == null){
            throw new IllegalArgumentException("IDs cannot be null!");
        }

        friendshipRepo.delete(new Tuple<>(id1,id2))
                .orElseThrow(()->new ValidationException("Friendship does not exist!"));
    }

    /**
     * Retrieves all existing friendships from the repository.
     *
     * @return an iterable collection of all {@link Friendship} entities
     */
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }
}