package service;

import domain.Friendship;

public interface FriendshipService {
    void addFriendship(Long id1, Long id2);
    void removeFriendship(Long id1, Long id2);
    Iterable<Friendship> getAllFriendships();
}