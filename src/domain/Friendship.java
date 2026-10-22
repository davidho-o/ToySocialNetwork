package domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Long> {
    private Long idUser1;
    private Long idUser2;
    private LocalDateTime date;

    // prietenie noua
    public Friendship(Long idUser1, Long idUser2, LocalDateTime date) {
        this(null, idUser1, idUser2, date);
    }

    // pt citirea din fisier
    public Friendship(Long id, Long idUser1, Long idUser2, LocalDateTime date) {
        super(id);
        this.idUser1 = idUser1;
        this.idUser2 = idUser2;
        this.date = date;
    }

    public Long getIdUser1() {
        return idUser1;
    }

    public void setIdUser1(Long idUser1) {
        this.idUser1 = idUser1;
    }

    public Long getIdUser2() {
        return idUser2;
    }

    public void setIdUser2(Long idUser2) {
        this.idUser2 = idUser2;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}