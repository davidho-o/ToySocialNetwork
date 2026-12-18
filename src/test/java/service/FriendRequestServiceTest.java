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

@ExtendWith(MockitoExtension.class)
public class FriendRequestServiceTest {
    @Mock
    private Repository<Long, FriendRequest> requestRepo;
    @Mock private Repository<Long, User> userRepo;
    @Mock private Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    private FriendRequestService service;

    @BeforeEach
    void setUp() {
        service = new FriendRequestService(requestRepo, userRepo, friendshipRepo);
    }

    @Test
    void sendRequestToYourselfThrows() {
        assertThrows(ValidationException.class, () -> service.sendRequest(1L, 1L));
    }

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

