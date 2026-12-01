package service;

import domain.*;
import domain.validators.ValidationException;
import repository.Repository;
import utils.events.ChangeEventType;
import utils.events.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for friend requests: sending a request, accepting or rejecting it, and listing the received requests.
 * It checks the rules of the lab: a user cannot send a request to themselves or to a friend,
 * nor when a PENDING request already exists between the two users (in either direction);
 * only the receiver can answer a request, and only once; when a request is APPROVED, the friendship is saved.
 * It is {@link Observable}: after every change of a request it notifies its observers
 * with an {@link EntityChangeEvent}.
 */
public class FriendRequestService implements Observable<EntityChangeEvent> {
    private final Repository<Long, FriendRequest> requestRepo;
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();
    /** The format of the dates shown for the friend requests, for example "01.12.2026 14:05". */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    /**
     * Creates the service. It must receive the same user and friendship repositories
     * as the other services, so all of them work on the same data.
     *
     * @param requestRepo    the repository for the friend requests
     * @param userRepo       the repository for the users, used to check that both users exist
     * @param friendshipRepo the repository for the friendships, used to check existing friendships
     *                       and to save the friendship when a request is approved
     */
    public FriendRequestService(Repository<Long, FriendRequest> requestRepo,
                                  Repository<Long, User> userRepo,
                                  Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    /**
     * Registers an observer, so it is notified after every change of a friend request.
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
     * @param event the event that describes the change of a friend request
     */
    @Override
    public void notifyObservers(EntityChangeEvent event) {
        observers.forEach(observer -> observer.update(event));
    }

    /**
     * Sends a friend request from one user to another. The new request is PENDING.
     * After it is saved, the observers are notified with an ADD event.
     *
     * @param fromId the ID of the user who sends the request
     * @param toId   the ID of the user who receives the request
     * @return the saved request, with the ID (and, in the database, the date) given when it was saved
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws ValidationException      if the two IDs are the same, one of the users does not exist,
     *                                  the users are already friends, or a PENDING request already exists
     *                                  between them, sent by either of them
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public FriendRequest sendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("IDs cannot be null!");
        }
        if (fromId.equals(toId)) {
            throw new ValidationException("You cannot send a friend request to yourself!");
        }

        userRepo.findOne(fromId).orElseThrow(() -> new ValidationException("User with ID " + fromId + " does not exist!"));
        userRepo.findOne(toId).orElseThrow(() -> new ValidationException("User with ID " + toId + " does not exist!"));

        if (friendshipRepo.findOne(new Tuple<>(fromId, toId)).isPresent()) {
            throw new ValidationException("These users are already friends!");
        }

        boolean pendingExists = !requestRepo.findAll(r -> r.getStatus() == StatusRequest.PENDING && isBetween(r, fromId, toId)).isEmpty();
        if (pendingExists) {
            throw new ValidationException("There is already a pending friend request between these users!");
        }

        FriendRequest request = new FriendRequest(fromId, toId);
        requestRepo.save(request);
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, request));
        return request;
    }

    /**
     * Accepts a friend request: its status becomes APPROVED and the friendship between the two users is saved.
     * After that, the observers are notified with an UPDATE event.
     *
     * @param requestId the ID of the request
     * @param userId    the ID of the user who answers, which must be the receiver of the request
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws ValidationException      if the request does not exist, the user is not its receiver,
     *                                  or the request was already answered
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public void acceptRequest(Long requestId, Long userId) {
        respond(requestId, userId, StatusRequest.APPROVED);
    }

    /**
     * Rejects a friend request: its status becomes REJECTED and no friendship is created.
     * After that, the observers are notified with an UPDATE event.
     *
     * @param requestId the ID of the request
     * @param userId    the ID of the user who answers, which must be the receiver of the request
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws ValidationException      if the request does not exist, the user is not its receiver,
     *                                  or the request was already answered
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public void rejectRequest(Long requestId, Long userId) {
        respond(requestId, userId, StatusRequest.REJECTED);
    }

    /**
     * Returns all the friend requests received by a user, with any status.
     *
     * @param userId the ID of the user
     * @return the requests whose receiver is the given user, ordered as the repository returns them
     * @throws IllegalArgumentException if the ID is null
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<FriendRequest> getReceivedRequests(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID cannot be null!");
        }
        return requestRepo.findAll(r -> r.getTo().equals(userId));
    }

    /**
     * Returns the friend requests received by a user, prepared for being shown in a table:
     * every request is turned into a {@link FriendRequestDTO} with the sender's name and the formatted date.
     *
     * @param userId the ID of the user
     * @return the received requests, with any status, ordered as the repository returns them
     * @throws IllegalArgumentException if the ID is null
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<FriendRequestDTO> getReceivedRequestDTOs(Long userId) {
        return getReceivedRequests(userId).stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Turns a friend request into the object shown in the table of received requests.
     * The sender's ID is replaced with their first and last name, and the date is formatted as "dd.MM.yyyy HH:mm"
     * (an empty text if the request has no date, as in the memory repository).
     *
     * @param request the request to convert
     * @return the request as a {@link FriendRequestDTO}
     */
    private FriendRequestDTO toDTO(FriendRequest request) {
        String fromName = userRepo.findOne(request.getFrom())
                .map(user -> user.getFirstName() + " " + user.getLastName())
                .orElse("(deleted user)");
        String date = request.getDate() == null ? "" : request.getDate().format(DATE_FORMAT);
        return new FriendRequestDTO(request.getId(), fromName, date, request.getStatus());
    }

    /**
     * Answers a friend request, for both {@link #acceptRequest(Long, Long)} and {@link #rejectRequest(Long, Long)}.
     * The request object is not changed: a new object with the same ID and the new status is saved,
     * so the UPDATE event can carry both versions. The status is saved before the friendship,
     * so a failure in between leaves an approved request without a friendship, which can be fixed
     * by sending a new request.
     *
     * @param requestId the ID of the request
     * @param userId    the ID of the user who answers
     * @param answer    the new status, APPROVED or REJECTED
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws ValidationException      if the request does not exist, the user is not its receiver,
     *                                  or the request was already answered
     */
    private void respond(Long requestId, Long userId, StatusRequest answer) {
        if (requestId == null || userId == null) {
            throw new IllegalArgumentException("IDs cannot be null!");
        }

        FriendRequest request = requestRepo.findOne(requestId)
                .orElseThrow(() -> new ValidationException("Friend request with ID " + requestId + " does not exist!"));

        if (!request.getTo().equals(userId)) {
            throw new ValidationException("Only the user who received the request can answer it!");
        }
        if (request.getStatus() != StatusRequest.PENDING) {
            throw new ValidationException("This friend request was already answered!");
        }

        FriendRequest answered = new FriendRequest(
                request.getId(), request.getFrom(), request.getTo(), answer, request.getDate());

        requestRepo.update(answered).ifPresent(notUpdated -> {
            throw new ValidationException("Friend request with ID " + notUpdated.getId() + " does not exist!");
        });

        if (answer == StatusRequest.APPROVED) {
            friendshipRepo.save(new Friendship(request.getFrom(), request.getTo(), LocalDateTime.now()));
        }

        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, answered, request));
    }

    /**
     * Checks whether a request is between two users, sent by either of them.
     *
     * @param request the request to check
     * @param userA   the ID of the first user
     * @param userB   the ID of the second user
     * @return true if the request was sent from A to B or from B to A
     */
    private boolean isBetween(FriendRequest request, Long userA, Long userB) {
        return (request.getFrom().equals(userA) && request.getTo().equals(userB))
                || (request.getFrom().equals(userB) && request.getTo().equals(userA));
    }
}