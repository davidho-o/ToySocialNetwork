package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class SocialNetworkService implements Service {

    private final Repository<Long, User> userRepo;
    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepo;

    public SocialNetworkService(Repository<Long, User> userRepo, Repository<Tuple<Long, Long>, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        syncFriends();
    }

    /*
    USERS
     */

    @Override
    public void addUser(User user) {
        if(userRepo.save(user)!=null){
            throw new ValidationException("User with given ID already exists!");
        }
    }

    @Override
    public User removeUser(Long id) {
        User user = userRepo.delete(id);

        if (user == null) {
            return null;
        }

        for (User friend : user.getFriends()) {
            friend.removeFriend(user);
        }

        List<Tuple<Long, Long>> toDelete = new ArrayList<>();
        for (Friendship friendship : friendshipRepo.findAll()) {
            Long id1 = friendship.getId().getLeft();
            Long id2 = friendship.getId().getRight();

            if (id1.equals(id) || id2.equals(id)) {
                toDelete.add(friendship.getId());
            }
        }

        for (Tuple<Long, Long> tuple : toDelete) {
            friendshipRepo.delete(tuple);
        }

        return user;
    }

    @Override
    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }

    /*
        FRIENDSHIPS
    */

    @Override
    public void addFriendship(Long id1, Long id2) {
        User u1 = userRepo.findOne(id1);
        User u2 = userRepo.findOne(id2);

        if (u1 == null || u2 == null) {
            throw new ValidationException("One or both users do not exist!");
        }

        Friendship friendship = new Friendship(id1, id2, LocalDateTime.now());

        if (friendshipRepo.save(friendship) != null) {
            throw new ValidationException("The friendship already exists!");
        }

        if (!u1.getFriends().contains(u2)) u1.addFriend(u2);
        if (!u2.getFriends().contains(u1)) u2.addFriend(u1);

    }

    @Override
    public void removeFriendship(Long id1, Long id2) {
        Friendship removed = friendshipRepo.delete(new Tuple<>(id1,id2));

        if(removed==null) throw new ValidationException("Friendship does not exist!");

        Long u1ID = removed.getId().getLeft();
        Long u2ID = removed.getId().getRight();

        User u1 = userRepo.findOne(u1ID);
        User u2 = userRepo.findOne(u2ID);

        if(u1!=null && u2!=null){
            u1.removeFriend(u2);
            u2.removeFriend(u1);
        }
    }

    @Override
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.findAll();
    }

    /*
    COMUNITIES
     */

    // helper function
    private void syncFriends(){
        Iterable<Friendship> friendships = friendshipRepo.findAll();

        for(Friendship friendship : friendships){
            Long u1 = friendship.getId().getLeft();
            Long u2 = friendship.getId().getRight();

            User firstUser = userRepo.findOne(u1);
            User secondUser = userRepo.findOne(u2);

            if (firstUser != null && secondUser != null) {
                if (!firstUser.getFriends().contains(secondUser)) firstUser.addFriend(secondUser);
                if (!secondUser.getFriends().contains(firstUser)) secondUser.addFriend(firstUser);
            }

        }
    }

    private void dfs(User user, Set<Long> visited, List<User> community) {
        if(!visited.contains(user.getId())){
            visited.add(user.getId());
            community.add(user);
            for(User friend: user.getFriends()){
                if(!visited.contains(friend.getId())) dfs(friend,visited,community);
            }
        }
    }

    private List<List<User>> getAllCommunities() {
        Set<Long> visited = new HashSet<>();
        List<List<User>> communities = new ArrayList<>();

        for(User user: userRepo.findAll()){
            if(!visited.contains(user.getId())){
                List<User> community = new ArrayList<>();
                dfs(user,visited,community);
                communities.add(community);
            }
        }

        return communities;
    }

    @Override
    public int numberOfCommunities() {
        List<List<User>> communties = getAllCommunities();
        return communties.size();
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

    @Override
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
