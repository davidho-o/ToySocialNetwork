package service;

import domain.User;
import repository.Repository;

import java.util.*;

public class CommunityService {
    private final Repository<Long, User> userRepo;

    public CommunityService(Repository<Long, User> userRepo) {
        this.userRepo = userRepo;
    }

    private void dfs(User user, Set<Long> visited, List<User> community) {
        if (!visited.contains(user.getId())) {
            visited.add(user.getId());
            community.add(user);
            for (User friend : user.getFriends()) {
                if (!visited.contains(friend.getId())) {
                    dfs(friend, visited, community);
                }
            }
        }
    }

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

    public int numberOfCommunities() {
        List<List<User>> communities = getAllCommunities();
        return communities.size();
    }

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

    private int maxDistanceFrom(User start) {
        Map<Long, Integer> dist = new HashMap<>();
        Queue<User> queue = new LinkedList<>();

        dist.put(start.getId(), 0);
        queue.add(start);
        int max = 0;

        while (!queue.isEmpty()) {
            User current = queue.poll();
            int d = dist.get(current.getId());
            max = Math.max(max, d);

            for (User friend : current.getFriends()) {
                if (!dist.containsKey(friend.getId())) {
                    dist.put(friend.getId(), d + 1);
                    queue.add(friend);
                }
            }
        }
        return max;
    }

    public Iterable<Iterable<User>> getMostSocialCommunity() {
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
}