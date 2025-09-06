package com.Bondly.message.service;

import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.friendReq.service.FriendService;
import com.Bondly.message.model.Message;
import com.Bondly.message.repository.MessageRepository;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(MessageService.class);

    public Message sendMessage(Long senderId, Long receiverId, String content) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        Message message = new Message();
        message.setContent(content);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setIsRead(false);

        return messageRepository.save(message);
    }

    public Page<Message> getMessagesBetweenUsers(Long user1Id, Long user2Id, Pageable pageable) {
        try {
            log.info("Fetching messages between users {} and {} with pageable: {}", user1Id, user2Id, pageable);
            Page<Message> result = messageRepository.findMessagesBetweenUsers(user1Id, user2Id, pageable);
            log.info("Found {} messages", result.getNumberOfElements());
            return result;
        } catch (Exception e) {
            log.error("Error fetching messages between users {} and {}", user1Id, user2Id, e);
            throw new RuntimeException("Failed to fetch messages", e);
        }
    }

    public Long getUnreadMessageCount(Long userId) {
        return messageRepository.countUnreadMessages(userId);
    }

    public Map<Long, Long> getUnreadMessageCounts(Long userId) {
        // Simplified implementation - return empty map for now
        return new HashMap<>();

    }

    @Transactional
    public void markMessagesAsRead(Long receiverId, Long senderId) {
        messageRepository.markMessagesAsRead(receiverId, senderId);
    }

    @Transactional
    public List<Message> getConversations(Long userId) {
        try {
            log.info("Fetching conversations for user: {}", userId);
            List<Message> conversations = messageRepository.findLatestConversations(userId);
            log.info("Found {} conversations for user {}", conversations.size(), userId);
            return conversations;
        } catch (Exception e) {
            log.error("Error fetching conversations for user: {}", userId, e);
            throw new RuntimeException("Failed to fetch conversations", e);
        }
    }

    public Long countUnreadMessagesFromSender(Long receiverId, Long senderId) {
        return messageRepository.countUnreadMessagesFromSender(receiverId, senderId);
    }
}