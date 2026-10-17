package domain;

import java.util.Objects;

public class Tuple <E1, E2>{
    private E1 e1;
    private E2 e2;

    public Tuple(E1 person1, E2 person2) {
        this.e1 = person1;
        this.e2 = person2;
    }

    public E1 getLeft() {
        return e1;
    }

    public void setLeft(E1 person1) {
        this.e1 = person1;
    }

    public E2 getRight() {
        return e2;
    }

    public void setRight(E2 person2) {
        this.e2 = person2;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tuple<?, ?> tuple = (Tuple<?, ?>) o;
        return (Objects.equals(e1, tuple.e1) && Objects.equals(e2, tuple.e2)) || (Objects.equals(e1, tuple.e2) && Objects.equals(e2, tuple.e1));
    }

    @Override
    public int hashCode() {
        return Objects.hash(e1) + Objects.hash(e2);
    }
}
