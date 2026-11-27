package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.PagingRepository;
import repository.Repository;
import util.paging.Page;
import util.paging.Pageable;

import java.util.stream.StreamSupport;

/**
 * Service class responsible for managing user business logic,
 * including adding users, removing users and their associated friendships, and retrieving users.
 */
public class UserService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    /**
     * Instantiates a new User service.
     *
     * @param userRepo       the repository for managing users
     * @param friendshipRepo the repository for managing friendships
     */
    public UserService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    /**
     * Adds and saves a new user entity to the repository.
     *
     * @param user the user entity to be added
     * @throws ValidationException if a user with the given ID already exists
     */
    public void addUser(User user) {
        userRepo.save(user).ifPresent(existing->{
                throw new ValidationException("User " + existing + " already exists!");
        });
    }

    /**
     * Removes an existing user by their ID and cleans up all associated friendships connected to them.
     *
     * @param id the ID of the user to be removed
     * @return the deleted {@link User} entity
     * @throws ValidationException if the ID is null or if no user with the specified ID was found
     */
    public User removeUser(Long id) {
        if(id==null) throw new ValidationException("ID cannot be null!");
        User user = userRepo.delete(id)
                .orElseThrow(()->new ValidationException("User with ID: " + id + " does not exist!"));

        StreamSupport.stream(friendshipRepo.findAll().spliterator(),false)
                .filter(f -> f.getId().getLeft().equals(id) || f.getId().getRight().equals(id))
                .map(Friendship::getId)
                .toList()
                .forEach(friendshipRepo::delete);

        return user;
    }

    /**
     * Retrieves all existing users from the repository.
     *
     * @return an iterable collection of all {@link User} entities
     */
    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }

    /**
     * Retrieves only the users on the requested page, ordered by id,
     * together with the total number of users.
     * Paging is available only when the users are stored in a database.
     *
     * @param pageNumber the number of the requested page, starting from 0
     * @param pageSize   the maximum number of users on a page
     * @return a {@link Page} with the users on the requested page and the total number of users;
     *         a page after the last one has no users
     * @throws IllegalArgumentException      if pageNumber is negative or pageSize is not positive
     * @throws UnsupportedOperationException if the user repository does not support paging
     */
    public Page<User> getUsersOnPage(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(userRepo instanceof PagingRepository<Long, User> pagingRepo)) {
            throw new UnsupportedOperationException("Paging is only available for the DATABASE repository!");
        }

        return pagingRepo.findAllOnPage(pageable);
    }

}