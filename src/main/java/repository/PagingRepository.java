package repository;

import domain.Entity;
import utils.paging.Pageable;
import utils.paging.Page;

/**
 * A {@link Repository} that can also return its entities one page at a time,
 * instead of loading all of them at once.
 *
 * @param <ID> the type of the entities' unique identifier
 * @param <E>  the type of the entities stored in the repository
 */
public interface PagingRepository<ID,E extends Entity<ID>> extends Repository<ID,E> {
    /**
     * Returns the entities on the requested page, together with the total number of entities.
     * A page after the last one is returned as an empty page.
     *
     * @param pageable the requested page number and page size, must not be null
     * @return a {@link Page} with the entities on the requested page and the total number of entities
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the entities cannot be loaded
     */
    Page<E> findAllOnPage(Pageable pageable);
}
