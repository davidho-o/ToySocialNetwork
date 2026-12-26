package repository;

import domain.Message;

import java.util.List;

public interface MessageRepository extends Repository<Long, Message> {
    List<Message> findConversation(Long userId1, Long userId2);
}