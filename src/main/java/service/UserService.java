package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;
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

}