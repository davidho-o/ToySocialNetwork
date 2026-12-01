package domain;

/**
 * The possible states of a {@link FriendRequest}.
 * A request is always created as {@link #PENDING} and can be answered only once,
 * becoming {@link #APPROVED} or {@link #REJECTED}; these two states are final.
 * In the database the state is stored as text, with {@link #name()},
 * and read back with {@link #valueOf(String)}.
 */
public enum StatusRequest {
    /** The request was sent and the receiver has not answered it yet. */
    PENDING,
    /** The receiver accepted the request, so the two users became friends. */
    APPROVED,
    /** The receiver refused the request; no friendship was created. */
    REJECTED
}
