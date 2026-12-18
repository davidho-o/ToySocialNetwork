package service;

import domain.*;
import domain.validators.ValidationException;
import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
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
                        f.getId(),
                        new Tuple<>(f.getId().getRight(),f.getId().getLeft())
                ))
                .collect(Collectors.groupingBy(Tuple::getLeft,
                        Collectors.mapping(Tuple::getRight,Collectors.toSet())));
    }

    /**
     * Computes the history of a user on a period (R1): the friendships the user made and the friend requests
     * the user sent or received in that period, ordered chronologically, the oldest first.
     * Both dates are included, so the period covers every moment from the start of {@code from}
     * to the end of {@code to}. A friendship has no status in the history; a request appears with its current status.
     *
     * @param userId the ID of the user whose history is computed
     * @param from   the first day of the period
     * @param to     the last day of the period
     * @return the activities of the user in the period, ordered by date; an empty list if there are none
     * @throws IllegalArgumentException if the ID or one of the dates is null
     * @throws ValidationException      if {@code from} is after {@code to}, or a user involved in an activity
     *                                  does not exist
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<ActivityEntry> activityHistory(Long userId, LocalDate from, LocalDate to){
        if(userId == null) throw new IllegalArgumentException("The user's id cannot be null!");

        if(from == null || to == null) throw new IllegalArgumentException("The dates cannot be null!");

        if(from.isAfter(to)) throw new ValidationException("The start date must not be after the end date!");

        Stream<ActivityEntry> friendshipEntries =
                StreamSupport.stream(friendshipRepo.findAll().spliterator(),false)
                        .filter(f-> {
                                    return (Objects.equals(f.getId().getLeft(), userId) ||
                                            Objects.equals(f.getId().getRight(), userId)) &&
                                            inPeriod(f.getDate(),from,to);
                                }
                        ).map(f -> friendshipToEntry(f, userId));


        Stream<ActivityEntry> requestEntries =
                StreamSupport.stream(requestRepo.findAll().spliterator(),false)
                        .filter(r->{
                            return (Objects.equals(r.getTo(), userId) ||
                                    Objects.equals(r.getFrom(), userId)) &&
                                    inPeriod(r.getDate(),from,to);
                        }).map(r -> requestToEntry(r,userId));


        return Stream.concat(friendshipEntries,requestEntries)
                .sorted(Comparator.comparing(ActivityEntry::date))
                .toList();
    }

    /**
     * Checks whether a moment is inside a period of days, both days included:
     * the moment must not be before the start of {@code from} and must be before the start of the day after {@code to}.
     *
     * @param d    the moment to check
     * @param from the first day of the period
     * @param to   the last day of the period
     * @return true if the moment is inside the period, false otherwise
     */
    private boolean inPeriod(LocalDateTime d, LocalDate from, LocalDate to){
        var start = from.atStartOfDay();
        var end = to.plusDays(1).atStartOfDay();

        return !d.isBefore(start) && d.isBefore(end);
    }

    /**
     * Turns a friendship of a user into an entry of their history. The other user of the entry is
     * the friend: the right user of the friendship if the given user is the left one, the left user otherwise.
     * The entry has no status, because a friendship is not a request.
     *
     * @param f      the friendship, which must contain the given user
     * @param userId the ID of the user whose history is computed
     * @return the history entry of type {@link ActivityType#FRIENDSHIP}, dated when the friendship was created
     * @throws ValidationException if the friend does not exist
     */
    private ActivityEntry friendshipToEntry(Friendship f, Long userId){
        Long otherId = Objects.equals(f.getId().getLeft(), userId) ? f.getId().getRight() : f.getId().getLeft();

        User u = findUser(otherId);

        return new ActivityEntry(f.getDate(), ActivityType.FRIENDSHIP, u, null);
    }

    /**
     * Finds the user with the given ID, used to show users (and not only their IDs) in the reports.
     *
     * @param id the ID of the user
     * @return the user with the given ID
     * @throws ValidationException if no user with the given ID exists
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    private User findUser(Long id) {
        return userRepo.findOne(id).orElseThrow(()->new ValidationException("User with ID " + id + " does not exist!"));
    }

    /**
     * Turns a friend request of a user into an entry of their history. If the user sent the request,
     * the entry is {@link ActivityType#REQUEST_SENT} and the other user is the receiver;
     * otherwise it is {@link ActivityType#REQUEST_RECEIVED} and the other user is the sender.
     *
     * @param r      the friend request, sent or received by the given user
     * @param userId the ID of the user whose history is computed
     * @return the history entry, dated when the request was sent and with the current status of the request
     * @throws ValidationException if the other user does not exist
     */
    private ActivityEntry requestToEntry(FriendRequest r, Long userId){
        boolean sent = Objects.equals(userId, r.getFrom());

        ActivityType type = sent ? ActivityType.REQUEST_SENT : ActivityType.REQUEST_RECEIVED;

        User u = sent ? findUser(r.getTo()) : findUser(r.getFrom());

        return new ActivityEntry(r.getDate(),type,u,r.getStatus());
    }

    /**
     * Computes the top users by number of friends (R2): the first {@code n} users of the whole network,
     * ordered by their number of friends, the highest first; users with the same number of friends
     * are ordered by last name and then by first name. Users without friends are included, with 0 friends.
     * The friendships are loaded only once, with {@link #friendsMap()}.
     *
     * @param n the maximum number of users in the report, at least 1
     * @return at most {@code n} users with their number of friends; fewer if the network has fewer users
     * @throws ValidationException if {@code n} is smaller than 1
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<UserStat> topUsers(int n){
        if(n<1) throw new ValidationException("The number of users cannot be less than 1 in top users!");

        Map<Long, Set<Long>> friends = friendsMap();

        return StreamSupport.stream(userRepo.findAll().spliterator(),false)
                .map(u-> new UserStat(u,friends.getOrDefault(u.getId(),Set.of()).size()))
                .sorted(Comparator.comparingLong(UserStat::friendCount)
                        .reversed()
                        .thenComparing(userStat -> userStat.user().getLastName())
                        .thenComparing(userStat -> userStat.user().getFirstName()))
                .limit(n)
                .toList();
    }

    /**
     * Computes the friend suggestions of a user (R3): the friends of their friends who are not the user
     * and are not already friends with the user. The friends of all the user's friends are put together,
     * with repetitions, so a suggested user appears once for every friend they have in common with the user;
     * counting the appearances gives the number of common friends.
     * The suggestions are ordered by the number of common friends, the highest first,
     * and then by last name and first name. The friendships are loaded only once, with {@link #friendsMap()}.
     *
     * @param userId the ID of the user who receives the suggestions
     * @return the suggested users with the number of common friends; an empty list if the user has no friends
     *         or all the friends of their friends are already their friends
     * @throws IllegalArgumentException if the ID is null
     * @throws ValidationException      if the user, or a suggested user, does not exist
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<FriendSuggestion> friendSuggestions(Long userId){
        User u = findUser(userId);

        Map<Long, Set<Long>> friends = friendsMap();

        Set<Long> myFriends = friends.getOrDefault(userId, Set.of());

        return myFriends.stream()
                .flatMap(uId-> friends.get(uId).stream())
                .filter(uId -> !Objects.equals(uId, userId) && !friends.get(userId).contains(uId))
                .collect(Collectors.groupingBy(Function.identity(),Collectors.counting()))
                .entrySet().stream()
                .map(e -> new FriendSuggestion(findUser(e.getKey()), e.getValue()))
                .sorted(Comparator.comparing(FriendSuggestion::commonFriends)
                        .reversed()
                        .thenComparing(fs-> fs.user().getLastName())
                        .thenComparing(fs-> fs.user().getFirstName()))                                               
                .toList();
    }


    /**
     * Computes the first part of the statistics of a user (R4): how many of the friend requests the user
     * sent or received have each status. Every status appears in the result, in the order of
     * {@link StatusRequest#values()}, with 0 if the user has no request with that status.
     *
     * @param userId the ID of the user whose requests are counted
     * @return one {@link StatusCount} for every status: PENDING, APPROVED and REJECTED
     * @throws IllegalArgumentException if the ID is null
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<StatusCount> requestStatusCounts(Long userId){
        if(userId == null) throw new IllegalArgumentException("The user's id cannot be null!");

        Map<StatusRequest, Long> counts = StreamSupport.stream(requestRepo.findAll().spliterator(),false)
                .filter(r-> Objects.equals(r.getTo(), userId) || Objects.equals(r.getFrom(), userId))
                .collect(Collectors.groupingBy(FriendRequest::getStatus, Collectors.counting()));

        return Arrays.stream(StatusRequest.values())
                .map(s -> new StatusCount(s, counts.getOrDefault(s,0L)))
                .toList();
    }

    /**
     * Computes the second part of the statistics of a user (R4): how many new friendships the user made
     * in every month. The months are kept together with their year, so December 2025 and December 2026
     * are counted separately. Only the months with at least one new friendship appear in the result.
     *
     * @param userId the ID of the user whose friendships are counted
     * @return the number of new friendships for every month with friendships, ordered chronologically;
     *         an empty list if the user has no friends
     * @throws IllegalArgumentException if the ID is null
     * @throws repository.RepositoryException if the database cannot be accessed
     */
    public List<MonthlyFriendships> friendshipsPerMonth(Long userId){
        if(userId == null) throw new IllegalArgumentException("The user's id cannot be null!");

        return StreamSupport.stream(friendshipRepo.findAll().spliterator(),false)
                .filter(f-> Objects.equals(f.getId().getLeft(), userId) || Objects.equals(f.getId().getRight(), userId))
                .map(f-> YearMonth.from(f.getDate()))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new MonthlyFriendships(e.getKey(),e.getValue()))
                .sorted(Comparator.comparing(MonthlyFriendships::month))
                .toList();
    }
}
