package utils.paging;

/**
 * A request for one page of data: which page is wanted and how many elements a page holds.
 * Pages are numbered from 0.
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Creates a new page request.
     *
     * @param pageNumber the number of the requested page, starting from 0
     * @param pageSize   the maximum number of elements on a page
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     */
    public Pageable(int pageNumber, int pageSize) {
        if(pageNumber<0 || pageSize<=0) throw new IllegalArgumentException("The number of a page cannot be less than 0 and its size has to be greater than 0.");
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Returns the number of the requested page.
     *
     * @return the page number, starting from 0
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Returns the maximum number of elements on a page.
     *
     * @return the page size, always greater than 0
     */
    public int getPageSize() {
        return pageSize;
    }
}
