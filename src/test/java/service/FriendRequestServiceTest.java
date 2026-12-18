package service;

import domain.*;
import domain.validators.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.Repository;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link FriendRequestService}: sending a friend request to yourself, sending a duplicate
 * PENDING request, accepting a request and rejecting a request.
 * The database is not used: the three repositories are replaced with Mockito mocks, which are told
 * what to answer ({@code when ... thenReturn}) and are asked at the end what the service did with them
 * ({@code verify}). A mock that was not told what to answer returns an empty value,
 * such as {@code Optional.empty()} or an empty list.
 */
@ExtendWith(MockitoExtension.class)
public class FriendRequestServiceTest {
    /** The mock that replaces the repository of the friend requests. */
    @Mock
    private Repository<Long, FriendRequest> requestRepo;
    /** The mock that replaces the repository of the users. */
    @Mock private Repository<Long, User> userRepo;
    /** The mock that replaces the repository of the friendships. */
    @Mock private Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    /** The real service under test, which works with the mocks instead of the database. */
    private FriendRequestService service;

    /**
     * Creates a new service with the mocks before every test, so the tests do not affect each other.
     * The service is built by hand, and not with {@code @InjectMocks}, because the three repositories
     * have the same type after erasure ({@code Repository}) and could be given in the wrong order.
     */
    @BeforeEach
    void setUp() {
        service = new FriendRequestService(requestRepo, userRepo, friendshipRepo);
    }

    /**
     * A user who sends a friend request to themselves gets a {@link ValidationException}.
     * No repository is needed, because the service refuses the request before reading any data.
     */
    @Test
    void sendRequestToYourselfThrows() {
        assertThrows(ValidationException.class, () -> service.sendRequest(1L, 1L));
    }

    /**
     * A second request between the same two users, while a PENDING request already exists between them,
     * gets a {@link ValidationException} and is not saved.
     * Both users exist and are not friends; the request repository holds the PENDING request, and its
     * {@code findAll(Predicate)} runs the real default method, so the filter of the service is really tested.
     */
    @Test
    void sendDuplicatePendingRequestThrows(){
        when(userRepo.findOne(1L)).thenReturn(Optional.of(new User(1L, "Ana", "Pop")));
        when(userRepo.findOne(2L)).thenReturn(Optional.of(new User(2L, "Mihai", "Ionescu")));

        FriendRequest existing = new FriendRequest(5L, 1L, 2L, StatusRequest.PENDING, LocalDateTime.now());

        when(requestRepo.findAll()).thenReturn(List.of(existing));
        when(requestRepo.findAll(any())).thenCallRealMethod();

        assertThrows(ValidationException.class, () -> service.sendRequest(1L, 2L));

        verify(requestRepo, never()).save(any());
    }

    /**
     * When the receiver accepts a PENDING request, the request is updated with the status APPROVED
     * and the friendship between the two users is saved.
     * The service does not change the request object, but sends a new one to {@code update}, so that object
     * is caught with an {@link ArgumentCaptor} to check its status.
     */
    @Test
    void acceptFriendShipTest(){
        FriendRequest friendRequest =  new FriendRequest(10L, 1L, 2L, StatusRequest.PENDING, LocalDateTime.now());
        when(requestRepo.findOne(10L)).thenReturn(Optional.of(friendRequest));

        service.acceptRequest(10L, 2L);

        ArgumentCaptor<FriendRequest> captor = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(captor.capture());
        assertEquals(StatusRequest.APPROVED, captor.getValue().getStatus());

        verify(friendshipRepo).save(any(Friendship.class));
    }

    /**
     * When the receiver rejects a PENDING request, the request is updated with the status REJECTED
     * and no friendship is saved.
     */
    @Test
    void rejectFriendShipTest(){

        FriendRequest friendRequest =  new FriendRequest(10L, 1L, 2L, StatusRequest.PENDING, LocalDateTime.now());
        when(requestRepo.findOne(10L)).thenReturn(Optional.of(friendRequest));

        service.rejectRequest(10L, 2L);

        ArgumentCaptor<FriendRequest> captor = ArgumentCaptor.forClass(FriendRequest.class);
        verify(requestRepo).update(captor.capture());
        assertEquals(StatusRequest.REJECTED, captor.getValue().getStatus());

        verify(friendshipRepo, never()).save(any());
    }
}

