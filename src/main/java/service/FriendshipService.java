package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.FriendshipPagingRepository;
import repository.Repository;
import repository.RepositoryException;
import utils.events.ChangeEventType;
import utils.events.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;
import utils.paging.Page;
import utils.paging.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class responsible for managing friendship business logic,
 * including adding, removing, and retrieving friendships between users.
 * It is {@link Observable}: after every change of the friendships it notifies its observers
 * with an {@link EntityChangeEvent}.
 */
public class FriendshipService implements Observable<EntityChangeEvent> {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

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
     * Registers an observer, so it is notified after every change of the friendships.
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
     * @param event the event that describes the change of a friendship
     */
    @Override
    public void notifyObservers(EntityChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }

    /**
     * Creates and saves a new friendship between two users identified by their IDs.
     * After the friendship is saved, the observers are notified with an ADD event.
     *
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws IllegalArgumentException if one of the IDs is null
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

        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, friendship));
    }

    /**
     * Removes an existing friendship between two users identified by their IDs.
     * After the friendship is removed, the observers are notified with a DELETE event.
     *
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws ValidationException if the friendship between the two users does not exist
     */
    public void removeFriendship(Long id1, Long id2) {
        if(id1 == null || id2 == null){
            throw new IllegalArgumentException("IDs cannot be null!");
        }

        Friendship deleted = friendshipRepo.delete(new Tuple<>(id1,id2))
                .orElseThrow(()->new ValidationException("Friendship does not exist!"));

        notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE,deleted));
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
     * @throws RepositoryException if the friendship repository does not support paging (it is not the DATABASE one)
     */
    public Page<User> getFriendsOnPage(Long userId, int pageNumber, int pageSize) {
        if (userId == null) {
            throw new IllegalArgumentException("ID cannot be null!");
        }

        userRepo.findOne(userId).orElseThrow(() -> new ValidationException("User with ID " + userId + " does not exist!"));

        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(friendshipRepo instanceof FriendshipPagingRepository pagingRepo)) {
            throw new RepositoryException("Paging is only available for the DATABASE repository!");
        }

        return pagingRepo.findFriendsOnPage(userId, pageable);
    }
}