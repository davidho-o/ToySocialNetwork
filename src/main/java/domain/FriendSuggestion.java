package domain;

/**
 * One row of the "friend suggestions" report (R3): a friend of a friend of the current user,
 * who is not yet a friend of the current user, together with the number of friends they have in common.
 * The suggestions are ordered by {@link #commonFriends()}, the highest number first.
 *
 * @param user          the suggested user
 * @param commonFriends the number of friends the suggested user and the current user have in common, at least 1
 */
public record FriendSuggestion(User user, long commonFriends) {
}
