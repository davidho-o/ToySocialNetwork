package domain;

import java.time.LocalDateTime;
import java.util.List;

public class Message extends Entity<Long>{
    private final User from;
    private final List<User> to;
    private final String text;
    private LocalDateTime date;
    private final Message reply;

    public Message(Long aLong, User from, List<User> to, String text, LocalDateTime date,Message reply) {
        super(aLong);
        this.from = from;
        this.to = to;
        this.text = text;
        this.date = date;
        this.reply = reply;
    }

    public Message(User from, List<User> to, String text, Message reply) {
        this(null, from, to, text, null, reply);
    }

    public User getFrom() {
        return from;
    }

    public String getText() {
        return text;
    }

    public List<User> getTo() {
        return to;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public Message getReply() {
        return reply;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
