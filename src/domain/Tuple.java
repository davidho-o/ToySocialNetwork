package domain;

public class Tuple<ID1,ID2>{
    private ID1 id1;
    private ID2 id2;

    public Tuple(ID1 id1, ID2 id2) {
        this.id1 = id1;
        this.id2 = id2;
    }

    public ID2 getRight() {
        return id2;
    }

    public void setRight(ID2 id2) {
        this.id2 = id2;
    }

    public ID1 getLeft() {
        return id1;
    }

    public void setLeft(ID1 id1) {
        this.id1 = id1;
    }
}
