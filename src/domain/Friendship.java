package domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Tuple<Long,Long>> {
    private LocalDateTime date;

    public Friendship(Long idUser1, Long idUser2, LocalDateTime date) {
        super(new Tuple<>(idUser1,idUser2));
        this.date = date;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}