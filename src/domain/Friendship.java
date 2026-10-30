package domain;

import java.time.LocalDateTime;

/**
 * Represents a friendship relation between two users in the social network.
 * Extends Entity using a compound key (Tuple of two Long user IDs).
 */
public class Friendship extends Entity<Tuple<Long, Long>> {
    private LocalDateTime date;

    /**
     * Constructs a Friendship instance between two users at a specified date and time.
     *
     * @param idUser1 the ID of the first user
     * @param idUser2 the ID of the second user
     * @param date    the creation date and time of the friendship
     */
    public Friendship(Long idUser1, Long idUser2, LocalDateTime date) {
        super(new Tuple<>(idUser1, idUser2));
        this.date = date;
    }

    /**
     * Gets the creation date and time of the friendship.
     *
     * @return the date and time when the friendship was created
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the creation date and time of the friendship.
     *
     * @param date the new creation date and time
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}