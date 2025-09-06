package com.Bondly.message.repository;

import com.Bondly.message.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE " +
            "(m.sender.id = :user1Id AND m.receiver.id = :user2Id) OR " +
            "(m.sender.id = :user2Id AND m.receiver.id = :user1Id)")
    Page<Message> findMessagesBetweenUsers(@Param("user1Id") Long user1Id,
                                           @Param("user2Id") Long user2Id,
                                           Pageable pageable);

    // Count unread messages for a user
    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver.id = :userId AND m.isRead = false")
    Long countUnreadMessages(@Param("userId") Long userId);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver.id = :receiverId AND m.sender.id = :senderId AND m.isRead = false")
    Long countUnreadMessagesFromSender(@Param("receiverId") Long receiverId,
                                       @Param("senderId") Long senderId);

    // Add this method for counting unread messages per sender
    @Query("SELECT m.sender.id, COUNT(m) FROM Message m WHERE m.receiver.id = :receiverId AND m.isRead = false GROUP BY m.sender.id")
    List<Object[]> countUnreadMessagesPerSender(@Param("receiverId") Long receiverId);

    // Mark messages as read
    @Modifying
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver.id = :receiverId AND m.sender.id = :senderId AND m.isRead = false")
    void markMessagesAsRead(@Param("receiverId") Long receiverId,
                            @Param("senderId") Long senderId);

    // Find latest messages for each conversation
    @Query("SELECT m FROM Message m " +
            "LEFT JOIN FETCH m.sender " +
            "LEFT JOIN FETCH m.receiver " +
            "WHERE m.id IN (" +
            "   SELECT MAX(m2.id) FROM Message m2 WHERE " +
            "   (m2.sender.id = :userId OR m2.receiver.id = :userId) " +
            "   GROUP BY " +
            "   CASE WHEN m2.sender.id = :userId THEN m2.receiver.id " +
            "   ELSE m2.sender.id END)")
    List<Message> findLatestConversations(@Param("userId") Long userId);



}