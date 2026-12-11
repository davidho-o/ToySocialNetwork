package domain;

import java.time.LocalDateTime;

/**
 * One row of the "history on a period" report (R1): something that happened to the current user
 * at a given moment, namely a friendship that was created or a friend request that was sent or received.
 * The entries of the report are ordered chronologically, by {@link #date()}.
 *
 * @param date      the moment of the activity: when the friendship was created or when the request was sent
 * @param type      what kind of activity this is: a friendship, a sent request or a received request
 * @param otherUser the other user involved: the new friend, the receiver of a sent request
 *                  or the sender of a received request
 * @param status    the current status of the request, or null if the entry is a friendship
 */
public record ActivityEntry(LocalDateTime date, ActivityType type, User otherUser, StatusRequest status) {
}
