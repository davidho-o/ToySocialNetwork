package repository;

/**
 * Enum representing the available types of persistence mechanisms
 * that can be used by the application repositories.
 */
public enum RepositoryType {

    /** In-memory data storage (stored temporarily in RAM during execution). */
    MEMORY,

    /** File-based data storage (persistent storage using files). */
    FILE,

    /** Database-based data storage (persistent storage using a relational database). */
    DATABASE
}