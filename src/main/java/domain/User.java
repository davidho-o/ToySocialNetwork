package domain;

import java.util.Objects;

/**
 * Represents a user in the social network application.
 * Extends Entity with a Long identifier.
 */
public class User extends Entity<Long> {
    private String firstName;
    private String lastName;
    private String username;
    private String password; // in hash

    /**
     * Constructs a User with the specified ID, first name, and last name.
     *
     * @param id        the unique identifier of the user
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     */
    public User(Long id, String firstName, String lastName) {
        this(id, firstName, lastName, null, null);
    }

    /**
     * Constructs a User with all its data, including the login credentials.
     *
     * @param id        the unique identifier of the user
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     * @param username  the unique name used to log in, or null if it is not known
     * @param password  the SHA-256 hash of the password (never the plain password), or null if it is not loaded
     */
    public User(Long id, String firstName, String lastName, String username, String password) {
        super(id);
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
    }

    /**
     * Constructs a new User without an ID. The ID is given later by the repository when the user is saved.
     *
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     */
    public User(String firstName, String lastName) {
        this(null, firstName, lastName);
    }

    /**
     * Gets the last name of the user.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    @Override
    public String toString() {
        return "User{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }

    /**
     * Gets the first name of the user.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name of the user.
     *
     * @param firstName the new first name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Sets the last name of the user.
     *
     * @param lastName the new last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the username of the user, the unique name used to log in.
     *
     * @return the username, or null if it is not known
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of the user.
     *
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the SHA-256 hash of the user's password.
     * The hash is loaded only when it is needed to log in, so for the users read in any other way it is null.
     *
     * @return the password hash, or null if it was not loaded
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password hash of the user.
     *
     * @param password the SHA-256 hash of the password (never the plain password)
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Compares this user with another object for equality.
     * Two users are considered equal if they have the same ID.
     *
     * @param o the object to compare with
     * @return true if the objects represent the same user, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(getId(), user.getId());
    }

    /**
     * Generates a hash code for this user based on its unique identifier.
     *
     * @return the calculated hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}