package utils.paging;

import java.util.List;

/**
 * The result of a paged query: the elements found on the requested page,
 * together with the total number of elements that exist in the data source.
 * The total is needed to compute how many pages there are.
 *
 * @param <E> the type of the elements on the page
 */
public class Page<E> {
    private final List<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Creates a new page.
     *
     * @param elementsOnPage        the elements on this page (an empty list if the page has no elements)
     * @param totalNumberOfElements the total number of elements in the data source, not only on this page
     */
    public Page(List<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Returns the total number of elements in the data source.
     *
     * @return the total number of elements, across all pages
     */
    public int getTotalNumberOfElements(){return this.totalNumberOfElements;}

    /**
     * Returns the elements on this page.
     *
     * @return the list of elements on this page, empty if there are none
     */
    public List<E> getElementsOnPage(){return this.elementsOnPage;}
}
