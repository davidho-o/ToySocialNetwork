package repository;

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
}