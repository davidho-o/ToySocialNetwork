package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.FriendshipPagingRepository;
import repository.Repository;
import util.paging.Page;
import util.paging.Pageable;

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

    /**
     * Retrieves only the friends of the given user that are on the requested page, ordered by id,
     * together with the total number of friends of that user.
     * Paging is available only when the friendships are stored in a database.
     *
     * @param userId     the ID of the user whose friends are returned
     * @param pageNumber the number of the requested page, starting from 0
     * @param pageSize   the maximum number of friends on a page
     * @return a {@link Page} with the friends on the requested page and the total number of friends;
     *         a page after the last one has no friends
     * @throws IllegalArgumentException      if userId is null, pageNumber is negative or pageSize is not positive
     * @throws ValidationException           if no user with the given ID exists
     * @throws UnsupportedOperationException if the friendship repository does not support paging
     */
    public Page<User> getFriendsOnPage(Long userId, int pageNumber, int pageSize) {
        if (userId == null) {
            throw new IllegalArgumentException("ID cannot be null!");
        }

        userRepo.findOne(userId).orElseThrow(() -> new ValidationException("User with ID " + userId + " does not exist!"));

        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(friendshipRepo instanceof FriendshipPagingRepository pagingRepo)) {
            throw new UnsupportedOperationException("Paging is only available for the DATABASE repository!");
        }

        return pagingRepo.findFriendsOnPage(userId, pageable);
    }
}