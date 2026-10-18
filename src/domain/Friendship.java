package domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Tuple<Long,Long>>{
    private final LocalDateTime date;

    public Friendship(Long id1, Long id2, LocalDateTime date) {
        super(new Tuple<>(id1, id2));
        this.date = date;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
