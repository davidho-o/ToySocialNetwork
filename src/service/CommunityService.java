package service;

import domain.User;

public interface CommunityService {
    int numberOfCommunities();
    Iterable<Iterable<User>> getMostSocialCommunity();
}