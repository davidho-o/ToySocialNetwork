package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.*;

/**
 * Service class responsible for managing community analysis, social graphs,
 * and network metrics based on users and their friendships.
 */
public class CommunityService {
    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long,Long>, Friendship> friendshipRepo;

    /**
     * Instantiates a new Community service.
     *
     * @param userRepo       the repository for managing users
     * @param friendshipRepo the repository for managing friendships
     */
    public CommunityService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    /**
     * Performs a Depth-First Search (DFS) traversal to find all connected users within a community.
     *
     * @param user      the current user being visited
     * @param visited   a set of IDs representing the visited users
     * @param community the list accumulating users that belong to the current community
     */
    private void dfs(User user, Set<Long> visited, List<User> community) {
        if (!visited.contains(user.getId())) {
            visited.add(user.getId());
            community.add(user);
            Map<Long, List<Long>> adj = createAdjancencyList();
            for (Long friendID : adj.get(user.getId())) {
                User friend = userRepo.findOne(friendID);
                if (!visited.contains(friend.getId())) {
                    dfs(friend, visited, community);
                }
            }
        }
    }

    /**
     * Finds and groups all disconnected social communities in the network.
     *
     * @return a list of communities, where each community is represented as a list of {@link User} entities
     */
    private List<List<User>> getAllCommunities() {
        Set<Long> visited = new HashSet<>();
        List<List<User>> communities = new ArrayList<>();

        for (User user : userRepo.findAll()) {
            if (!visited.contains(user.getId())) {
                List<User> community = new ArrayList<>();
                dfs(user, visited, community);
                communities.add(community);
            }
        }

        return communities;
    }

    /**
     * Calculates the total number of distinct communities in the social network.
     *
     * @return the number of communities
     */
    public int numberOfCommunities() {
        List<List<User>> communities = getAllCommunities();
        return communities.size();
    }

    /**
     * Calculates the longest shortest path (diameter or maximum eccentricity) within a given community.
     *
     * @param community the list of users forming the community
     * @return the maximum path length (sociability degree) in the community
     */
    private int getLongestPath(List<User> community) {
        int max = 0;
        for (User u : community) {
            int ecc = maxDistanceFrom(u);
            if (ecc > max) {
                max = ecc;
            }
        }
        return max;
    }

    /**
     * Calculates the maximum distance (eccentricity) from a starting user to any other reachable user
     * in the community using Breadth-First Search (BFS).
     *
     * @param start the starting user
     * @return the maximum distance from the start user
     */
    private int maxDistanceFrom(User start) {
        Map<Long, Integer> dist = new HashMap<>();
        Queue<User> queue = new LinkedList<>();

        dist.put(start.getId(), 0);
        queue.add(start);
        int max = 0;

        Map<Long,List<Long>> adj = createAdjancencyList();

        while (!queue.isEmpty()) {
            User current = queue.poll();
            int d = dist.get(current.getId());
            max = Math.max(max, d);

            for (Long friendID : adj.get(current.getId())) {
                User friend = userRepo.findOne(friendID);
                if (!dist.containsKey(friend.getId())) {
                    dist.put(friend.getId(), d + 1);
                    queue.add(friend);
                }
            }
        }
        return max;
    }

    /**
     * Retrieves the most "sociable" communities (the ones with the longest path or diameter).
     *
     * @return an iterable collection of communities, each represented as an iterable of {@link User} entities
     */
    public Iterable<Iterable<User>> getMostSocialCommunities() {
        List<List<User>> communities = getAllCommunities();
        if (communities.isEmpty()) {
            return Collections.emptyList();
        }

        int maxPath = -1;
        List<Iterable<User>> result = new ArrayList<>();

        for (List<User> community : communities) {
            int len = getLongestPath(community);
            if (len > maxPath) {
                maxPath = len;
                result.clear();
                result.add(community);
            } else if (len == maxPath) {
                result.add(community);
            }
        }
        return result;
    }

    /**
     * Creates an adjacency list representing the friendship graph network.
     *
     * @return a map where each key is a user ID and the value is a list of their friends' IDs
     */
    private Map<Long, List<Long>> createAdjancencyList(){
        Map<Long, List<Long>> adj = new HashMap<>();

        for(User u: userRepo.findAll()){
            adj.put(u.getId(),new ArrayList<>());
        }

        for(Friendship f: friendshipRepo.findAll()){
            adj.get(f.getId().getLeft()).add(f.getId().getRight());
            adj.get(f.getId().getRight()).add(f.getId().getLeft());
        }

        return adj;
    }
}