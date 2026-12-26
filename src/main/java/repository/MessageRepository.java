package repository;

import domain.Message;

import java.util.List;

/**
 * A repository for messages that can also load the conversation between two users.
 */
public interface MessageRepository extends Repository<Long, Message> {
    /**
     * Finds all the messages sent by one of the two users to the other, in chronological order.
     * A message sent to several users is included, with all its receivers, if the other user is one of them.
     *
     * @param userId1 the ID of one of the users, must not be null
     * @param userId2 the ID of the other user, must not be null
     * @return the messages of the conversation, from the oldest to the newest; empty if there are none
     * @throws IllegalArgumentException if one of the IDs is null
     * @throws RepositoryException      if the messages cannot be read
     */
    List<Message> findConversation(Long userId1, Long userId2);
}