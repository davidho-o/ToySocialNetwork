package domain;

/**
 * The kinds of activity shown in the "history on a period" report (R1), one for every {@link ActivityEntry}.
 */
public enum ActivityType {
    /** The current user became friends with another user. */
    FRIENDSHIP,
    /** The current user sent a friend request to another user. */
    REQUEST_SENT,
    /** The current user received a friend request from another user. */
    REQUEST_RECIEVED
}
