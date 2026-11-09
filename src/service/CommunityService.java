package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import repository.Repository;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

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
     * @param userID      the current user's id being visited
     * @param adj the adjacent list to see a nodes friendships
     * @param visited   a set of IDs representing the visited users
     * @param communityIDs the list accumulating users' id that belong to the current community
     */
    private void dfs(Long userID, Map<Long,List<Long>> adj, Set<Long> visited, List<Long> communityIDs) {
        visited.add(userID);
        communityIDs.add(userID);

        adj.getOrDefault(userID, Collections.emptyList())
                .stream()
                .filter(neighborID -> !visited.contains(neighborID))
                .forEach(neighborID -> dfs(neighborID,adj,visited,communityIDs));
    }

    /**
     * Finds and groups all disconnected social communities in the network.
     *
     * @return a list of communities, where each community is represented as a list of {@link User} entities
     */
    private List<List<User>> getAllCommunities() {
        Map<Long,List<Long>> adj = createAdjacencyList();
        Set<Long> visited = new HashSet<>();
        List<List<User>> communities = new ArrayList<>();

        adj.keySet().forEach(userID ->{
            if(!visited.contains(userID)){
                List<Long> communityIDs = new ArrayList<>();
                dfs(userID,adj,visited,communityIDs);

                List<User> communityUsers = communityIDs
                        .stream()
                        .map(userRepo::findOne)
                        .flatMap(Optional::stream)
                        .toList();

                communities.add(communityUsers);
            }
        });

        return communities;
    }

    /**
     * Calculates the total number of distinct communities in the social network.
     *
     * @return the number of communities
     */
    public int numberOfCommunities() {
        return getAllCommunities().size();
    }

    /**
     * Calculates the longest shortest path (diameter or maximum eccentricity) within a given community.
     *
     * @param community the list of users forming the community
     * @param adj the adjacent list to see a nodes friendships
     * @return the maximum path length (sociability degree) in the community
     */
    private int getLongestPath(List<User> community, Map<Long,List<Long>> adj) {
        return community.stream()
                .mapToInt(user -> maxDistanceFrom(user.getId(), adj))
                .max()
                .orElse(0);
    }

    /**
     * Calculates the maximum distance (eccentricity) from a starting user to any other reachable user
     * in the community using Breadth-First Search (BFS).
     *
     * @param startID the starting user's ID
     * @param adj the adjacent list to see a nodes friendships
     * @return the maximum distance from the start user
     */
    private int maxDistanceFrom(Long startID, Map<Long,List<Long>> adj) {
        Map<Long, Integer> dist = new HashMap<>();
        Queue<Long> queue = new LinkedList<>();

        dist.put(startID, 0);
        queue.add(startID);
        int max = 0;

        while (!queue.isEmpty()) {
            Long current = queue.poll();
            int currentDist = dist.get(current);
            max = Math.max(max, currentDist);

            adj.getOrDefault(current,Collections.emptyList()).stream()
                    .filter(neighbor -> !dist.containsKey(neighbor))
                    .forEach(neighbor -> {
                        dist.put(neighbor,currentDist+1);
                        queue.add(neighbor);
                    });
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

        Map<Long,List<Long>> adj = createAdjacencyList();

        int maxDiameter = communities.stream()
                .mapToInt(c -> getLongestPath(c, adj))
                .max()
                .orElse(-1);

        return communities.stream()
                .filter(c -> getLongestPath(c, adj) == maxDiameter)
                .collect(Collectors.toList());
    }

    /**
     * Creates an adjacency list representing the friendship graph network.
     * Built using Stream API
     *
     * @return a map where each key is a user ID and the value is a list of their friends' IDs
     */
    private Map<Long, List<Long>> createAdjacencyList(){
        Map<Long, List<Long>> adj = new HashMap<>();

        StreamSupport.stream(userRepo.findAll().spliterator(),false)
                .forEach(u-> adj.put(u.getId(), new ArrayList<>()));

        StreamSupport.stream(friendshipRepo.findAll().spliterator(),false)
                .forEach(f->{
                    Long u1 = f.getId().getLeft();
                    Long u2 = f.getId().getRight();

                    if(adj.containsKey(u1) && adj.containsKey(u2)){
                        adj.get(u1).add(u2);
                        adj.get(u2).add(u1);
                    }
                });
        return adj;
    }
}