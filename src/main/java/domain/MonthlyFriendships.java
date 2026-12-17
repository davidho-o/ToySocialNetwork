package domain;

import java.time.YearMonth;

/**
 * One value of the "statistics" report (R4): how many new friendships were created in a month.
 *
 * @param month the month (with its year) in which the friendships were created
 * @param count the number of friendships created in that month
 */
public record MonthlyFriendships(YearMonth month, long count) {
}
