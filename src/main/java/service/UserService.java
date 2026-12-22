package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.PagingRepository;
import repository.Repository;
import repository.RepositoryException;
import utils.events.ChangeEventType;
import utils.events.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;
import utils.paging.Page;
import utils.paging.Pageable;
import repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Service class responsible for managing user business logic,
 * including adding users, removing users and their associated friendships, and retrieving users.
 * It is {@link Observable}: after every change of the users it notifies its observers
 * with an {@link EntityChangeEvent}.
 */
public class UserService implements Observable<EntityChangeEvent> {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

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
     * Registers an observer, so it is notified after every change of the users.
     *
     * @param observer the observer to register
     */
    @Override
    public void addObserver(Observer<EntityChangeEvent> observer) {
        observers.add(observer);
    }

    /**
     * Unregisters an observer, so it is no longer notified.
     *
     * @param observer the observer to unregister
     */
    @Override
    public void removeObserver(Observer<EntityChangeEvent> observer) {
        observers.remove(observer);
    }

    /**
     * Sends the given event to all the registered observers.
     *
     * @param event the event that describes the change of a user
     */
    @Override
    public void notifyObservers(EntityChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }

    /**
     * Creates the account of a new user and saves it to the repository.
     * The password is hashed here, so the plain password never reaches the repository.
     * After the user is saved, the observers are notified with an ADD event.
     *
     * @param user        the user to be added, with the names and the username already set
     * @param rawPassword the plain password chosen for the account
     * @throws ValidationException if the username or the password does not respect the rules,
     *                             the username is already taken, or the user is not valid
     * @throws RepositoryException if the user repository cannot search by username (it is not the DATABASE one)
     *                             or the user cannot be saved
     */
    public void addUser(User user, String rawPassword) {
        validateCredentials(user.getUsername(), rawPassword);

        if (userRepository().findByUsername(user.getUsername()).isPresent()) {
            throw new ValidationException("The username " + user.getUsername() + " is already taken!");
        }

        user.setPassword(hashPassword(rawPassword));

        userRepo.save(user).ifPresent(existing -> {
            throw new ValidationException("User " + existing + " already exists!");
        });
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, user));
    }

    /**
     * Checks the format of the username and the length of the password, and collects all the problems
     * in a single exception. These rules are not in the user validator, because that one is also used
     * when a user is edited, and then the username and the password are not given.
     *
     * @param username    the username to check
     * @param rawPassword the plain password to check
     * @throws ValidationException if the username or the password does not respect the rules
     */
    private void validateCredentials(String username, String rawPassword) {
        String message = "";
        if (username == null || !username.matches("^[a-z0-9._-]{3,30}$")) {
            message += "The username must have 3-30 characters: lowercase letters, digits, '.', '_' or '-'!\n";
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            message += "The password must have at least 4 characters!\n";
        }
        if (!message.isEmpty()) {
            throw new ValidationException(message);
        }
    }

    /**
     * Removes an existing user by their ID and cleans up all associated friendships connected to them.
     * After the user is removed, the observers are notified with a DELETE event.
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

        notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE, user));

        return user;
    }

    /**
     * Updates the first and last name of an existing user.
     * The given user must have the ID of the user to change and the new names.
     * After the user is updated, the observers are notified with an UPDATE event
     * that also contains the user as it was before the change.
     *
     * @param user the user with the ID of an existing user and the new names
     * @throws IllegalArgumentException if the user or its ID is null
     * @throws ValidationException if no user with the given ID exists or the new names are not valid
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public void updateUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("The user and its ID cannot be null!");
        }

        User oldUser = userRepo.findOne(user.getId())
                .orElseThrow(() -> new ValidationException("User with ID: " + user.getId() + " does not exist!"));

        userRepo.update(user).ifPresent(notUpdated -> {
            throw new ValidationException("User with ID: " + notUpdated.getId() + " does not exist!");
        });

        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, user, oldUser));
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
     * @throws RepositoryException if the user repository does not support paging (it is not the DATABASE one)
     */
    public Page<User> getUsersOnPage(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(userRepo instanceof PagingRepository<Long, User> pagingRepo)) {
            throw new RepositoryException("Paging is only available for the DATABASE repository!");
        }

        return pagingRepo.findAllOnPage(pageable);
    }

    /**
     * Returns the user repository as one that can also search by username.
     *
     * @return the user repository of this service
     * @throws RepositoryException if the user repository cannot search by username (it is not the DATABASE one)
     */
    private UserRepository userRepository() {
        if (!(userRepo instanceof UserRepository repository)) {
            throw new RepositoryException("Login is only available for the DATABASE repository!");
        }
        return repository;
    }

    /**
     * Computes the SHA-256 hash of a password, in the same format as the one stored in the database.
     *
     * @param rawPassword the plain password
     * @return the hash, as 64 lowercase hexadecimal characters
     */
    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /**
     * Checks the username and the password of a user who wants to log in.
     * The error message is the same for an unknown username and for a wrong password,
     * so it does not reveal which usernames exist.
     *
     * @param username    the username; the spaces around it are ignored
     * @param rawPassword the plain password
     * @return the authenticated user, without the password hash
     * @throws ValidationException if a field is empty, or the username or the password is wrong
     * @throws RepositoryException if the user repository cannot search by username (it is not the DATABASE one)
     *                             or the database cannot be accessed
     */
    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("Username and password must not be empty!");
        }

        User user = userRepository().findByUsername(username.trim())
                .filter(found -> found.getPassword().equals(hashPassword(rawPassword)))
                .orElseThrow(() -> new ValidationException("Wrong username or password!"));

        user.setPassword(null);   // the hash is no longer needed after the check
        return user;
    }

}