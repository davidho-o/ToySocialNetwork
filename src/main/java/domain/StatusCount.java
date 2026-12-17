package domain;

/**
 * One value of the "statistics" report (R4): how many friend requests have a given status.
 *
 * @param status the status of the requests: PENDING, APPROVED or REJECTED
 * @param count  the number of requests with that status, 0 if there are none
 */
public record StatusCount(StatusRequest status, long count) {
}
