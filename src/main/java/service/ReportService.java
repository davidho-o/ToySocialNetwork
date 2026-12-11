package service;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Service that computes the reports of the social network for the current user:
 * the history on a period (R1), the top users by number of friends (R2),
 * the friend suggestions (R3) and the statistics of the requests and friendships (R4).
 * The reports are computed on demand, only from the existing users, friendships and friend requests,
 * with streams and without loops; every report is returned as a list of records, never as a {@code Map}.
 * The service only reads data, so it does not change anything and does not notify observers.
 */
public class ReportService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;
    private final Repository<Long, FriendRequest> requestRepo;

    /**
     * Creates the service. It must receive the same repositories as the other services,
     * so the reports are computed on the same data the rest of the application works with.
     *
     * @param userRepo       the repository for the users, used to find the users shown in the reports
     * @param friendshipRepo the repository for the friendships, used to find who is friends with whom and since when
     * @param requestRepo    the repository for the friend requests, used for the history and the statistics
     */
    public ReportService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo, Repository<Long, FriendRequest> requestRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
    }

    /**
     * Loads all the friendships once and groups them by user: for every user, the IDs of their friends.
     * A friendship is stored only once (for example as (1, 2), never also as (2, 1)), so every friendship
     * is first turned into both directions, a -> b and b -> a; otherwise the second user would not see
     * the first one as a friend. Used by the reports that need the friends of many users (R2 and R3),
     * instead of reading the friends of every user separately.
     * A user without friends does not appear in the map, so it must be read with
     * {@code getOrDefault(id, Set.of())}.
     *
     * @return a map from the ID of a user to the set of the IDs of their friends
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    private Map<Long, Set<Long>> friendsMap(){
        return StreamSupport.stream(friendshipRepo.findAll().spliterator(), false)
                .flatMap(f -> Stream.of(
                        f.getId(),                                                  // a -> b
                        new Tuple<>(f.getId().getRight(), f.getId().getLeft())))   // b -> a
                .collect(Collectors.groupingBy(Tuple::getLeft,
                        Collectors.mapping(Tuple::getRight, Collectors.toSet())));
    }
}
