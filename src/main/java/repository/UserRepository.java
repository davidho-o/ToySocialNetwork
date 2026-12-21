package repository;

import domain.User;
import java.util.Optional;

/**
 * A paging repository for users that can also find a user by username, which is needed to log in.
 * The services check with {@code instanceof} whether the user repository they get has this ability,
 * in the same way they check for paging.
 */
public interface UserRepository extends PagingRepository<Long, User> {
    /**
     * Finds the user with the given username, together with the hash of the password,
     * so that the service can check the password at login.
     *
     * @param username the username to look for, must not be null
     * @return the user, or an empty Optional if no user has this username
     * @throws IllegalArgumentException if username is null
     * @throws RepositoryException      if the users cannot be read
     */
    Optional<User> findByUsername(String username);
}