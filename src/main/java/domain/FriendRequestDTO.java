package domain;

/**
 * Data Transfer Object for a received friend request, made only for being shown in a table.
 * Unlike {@link FriendRequest}, which keeps the sender by ID (like the database table),
 * it already contains the sender's name and the date as text, so the window does not have to look anything up.
 * It is created by the friend request service and is never saved.
 */
public class FriendRequestDTO {
    private final Long id;
    private final String fromName;
    private final String date;
    private final StatusRequest status;

    /**
     * Creates the object with all the data shown for a friend request.
     *
     * @param id       the ID of the friend request, used when the request is accepted or rejected
     * @param fromName the first and last name of the user who sent the request
     * @param date     the date when the request was sent, already formatted as text
     * @param status   the state of the request
     */
    public FriendRequestDTO(Long id, String fromName, String date, StatusRequest status) {
        this.id = id;
        this.fromName = fromName;
        this.date = date;
        this.status = status;
    }

    /**
     * Returns the ID of the friend request.
     *
     * @return the ID of the request
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the name of the user who sent the request (shown in the "From" column).
     *
     * @return the sender's first and last name
     */
    public String getFromName() {
        return fromName;
    }

    /**
     * Returns the date when the request was sent (shown in the "Date" column).
     *
     * @return the formatted date, or an empty text if the request has no date
     */
    public String getDate() {
        return date;
    }

    /**
     * Returns the state of the request (shown in the "Status" column).
     *
     * @return PENDING, APPROVED or REJECTED
     */
    public StatusRequest getStatus() {
        return status;
    }
}
