package domain;

/**
 * One row of the "top users" report (R2): a user and the number of friends they have.
 * The rows are ordered by {@link #friendCount()}, the highest number first, and by name when the numbers are equal.
 *
 * @param user        the user
 * @param friendCount the number of friends of the user, 0 if they have none
 */
public record UserStat (User user, long friendCount){
}
