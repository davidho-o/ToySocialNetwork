package domain;

import java.util.Objects;

/**
 * Defines a generic Tuple of two elements.
 * Used primarily to represent compound identifiers (such as pairs of entity IDs).
 *
 * @param <ID1> the type of the first element (left)
 * @param <ID2> the type of the second element (right)
 */
public class Tuple<ID1, ID2> {
    private ID1 id1;
    private ID2 id2;

    /**
     * Constructs a Tuple with two specified elements.
     *
     * @param id1 the first element
     * @param id2 the second element
     */
    public Tuple(ID1 id1, ID2 id2) {
        this.id1 = id1;
        this.id2 = id2;
    }

    /**
     * Gets the second (right) element of the tuple.
     *
     * @return the right element
     */
    public ID2 getRight() {
        return id2;
    }

    /**
     * Sets the second (right) element of the tuple.
     *
     * @param id2 the new right element
     */
    public void setRight(ID2 id2) {
        this.id2 = id2;
    }

    /**
     * Gets the first (left) element of the tuple.
     *
     * @return the left element
     */
    public ID1 getLeft() {
        return id1;
    }

    /**
     * Sets the first (left) element of the tuple.
     *
     * @param id1 the new left element
     */
    public void setLeft(ID1 id1) {
        this.id1 = id1;
    }

    /**
     * Checks if this tuple is equal to another object.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tuple<?, ?> tuple = (Tuple<?, ?>) o;

        boolean direct = Objects.equals(id1, tuple.id1) && Objects.equals(id2, tuple.id2);
        boolean invers = Objects.equals(id1, tuple.id2) && Objects.equals(id2, tuple.id1);

        return direct || invers;
    }

    /**
     * Generates the hash code for this tuple based on its elements.
     *
     * @return the calculated hash code
     */
    @Override
    public int hashCode() {
        int h1 = (id1 != null) ? id1.hashCode() : 0;
        int h2 = (id2 != null) ? id2.hashCode() : 0;
        return h1 + h2;
    }
}