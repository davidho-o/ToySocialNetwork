package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import utils.paging.Page;
import utils.paging.Pageable;

/**
 * A {@link Repository} of {@link Friendship} entities that can also return
 * the friends of a user one page at a time.
 */
public interface FriendshipPagingRepository extends Repository<Tuple<Long,Long>, Friendship>{
    /**
     * Returns the friends of the given user on the requested page, ordered by id,
     * together with the total number of friends of that user.
     * A page after the last one is returned as an empty page.
     * A user that does not exist is treated like a user without friends.
     *
     * @param userId   the id of the user whose friends are returned, must not be null
     * @param pageable the requested page number and page size, must not be null
     * @return a {@link Page} with the friends on the requested page and the total number of friends
     * @throws IllegalArgumentException if userId or pageable is null
     * @throws RepositoryException if the friends cannot be loaded
     */
    Page<User> findFriendsOnPage(Long userId, Pageable pageable);
}
