package repository;

import java.sql.SQLException;

/**
 * Custom runtime exception class for repository-related errors and failures.
 * Used to signal issues during data access, persistence operations, or entity management.
 */
public class RepositoryException extends RuntimeException {

    /**
     * Constructs a new repository exception with the specified detail message.
     *
     * @param message the detail message explaining the reason for the exception
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     * Constructs a new repository exception with the specified detail message and cause.
     *
     * @param message the detail message explaining the reason for the exception
     * @param cause   the underlying cause (which is saved for later retrieval by the {@link Throwable#getCause()} method)
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a repository exception with a specific message, depending on what went wrong in the database.
     *
     * @param action what the repository was trying to do (e.g. "save the user")
     * @param e      the exception thrown by the database
     * @return a repository exception with a message that can be shown to the user
     */
    public static RepositoryException fromSQLException(String action, SQLException e) {
        String state = e.getSQLState();

        if (state == null) {
            return new RepositoryException("Couldn't " + action + ": unknown database error.", e);
        }

        switch (state) {
            case "22001" -> {
                return new RepositoryException("Couldn't " + action + ": a value is too long.", e);
            }
            case "23505" -> {
                return new RepositoryException("Couldn't " + action + ": it already exists.", e);
            }
            case "23503" -> {
                return new RepositoryException("Couldn't " + action + ": it refers to a user that doesn't exist.", e);
            }
        }

        //safety net
        if (state.startsWith("08")) {
            return new RepositoryException("Couldn't " + action + ": the database is not reachable. Check that the server is running.", e);
        }
        if (state.startsWith("28")) {
            return new RepositoryException("Couldn't " + action + ": wrong database user or password.", e);
        }
        if (state.startsWith("23")) {
            return new RepositoryException("Couldn't " + action + ": a database rule was broken.", e);
        }

        return new RepositoryException("Couldn't " + action + ": database error.", e);
    }
}