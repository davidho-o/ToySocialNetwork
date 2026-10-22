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
            int path = maxDFSPath(u, new HashSet<>());
            if (path > max) {
                max = path;
            }
        }
        return max;
    }

    private int maxDFSPath(User user, Set<Long> visited) {
        visited.add(user.getId());
        int max = 0;
        for (User friend : user.getFriends()) {
            if (!visited.contains(friend.getId())) {
                int currentDist = 1 + maxDFSPath(friend, new HashSet<>(visited));
                if (currentDist > max) {
                    max = currentDist;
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

        List<User> mostSocial = new ArrayList<>();
        int maxPath = -1;

        for (List<User> community : communities) {
            int longestPathInComm = getLongestPath(community);
            if (longestPathInComm > maxPath) {
                maxPath = longestPathInComm;
                mostSocial = community;
            }
        }

        List<Iterable<User>> result = new ArrayList<>();
        result.add(mostSocial);
        return result;
    }
}