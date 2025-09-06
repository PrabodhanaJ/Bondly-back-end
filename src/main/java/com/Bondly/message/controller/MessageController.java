package com.Bondly.message.controller;

import com.Bondly.message.dto.ConversationDto;
import com.Bondly.message.dto.MessageDto;
import com.Bondly.message.model.Message;
import com.Bondly.message.service.MessageService;
import com.Bondly.profile.dto.SendMessageRequest;
import com.Bondly.user.dto.UserDto;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(MessageController.class);


    @PostMapping
    public ResponseEntity<MessageDto> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Message message = messageService.sendMessage(sender.getId(), request.getReceiverId(), request.getContent());
        return ResponseEntity.ok(convertToDto(message));
    }

    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<Message> latestMessages = messageService.getConversations(user.getId());

            // Ensure all lazy-loaded relationships are initialized
            latestMessages.forEach(message -> {
                // Force initialization of sender and receiver
                if (message.getSender() != null) {
                    message.getSender().getId();
                    message.getSender().getFirstName();
                    message.getSender().getLastName();
                    message.getSender().getProfilePictureUrl();
                }
                if (message.getReceiver() != null) {
                    message.getReceiver().getId();
                    message.getReceiver().getFirstName();
                    message.getReceiver().getLastName();
                    message.getReceiver().getProfilePictureUrl();
                }
            });

            List<ConversationDto> conversations = latestMessages.stream()
                    .map(this::convertToConversationDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            log.error("Error in getConversations for user: {}",
                    SecurityContextHolder.getContext().getAuthentication().getName(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch conversations", "message", e.getMessage()));
        }
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadMessageCount() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long unreadCount = messageService.getUnreadMessageCount(user.getId());
        return ResponseEntity.ok(unreadCount);
    }

    @GetMapping("/unread/counts")
    public ResponseEntity<Map<Long, Long>> getUnreadMessageCounts() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // For now, return empty map - implement this properly later
        Map<Long, Long> unreadCounts = new HashMap<>();
        return ResponseEntity.ok(unreadCounts);
    }

    @PutMapping("/{senderId}/read")
    public ResponseEntity<Void> markMessagesAsRead(@PathVariable Long senderId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User receiver = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        messageService.markMessagesAsRead(receiver.getId(), senderId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/conversation/{otherUserId}")
    @Transactional
    public ResponseEntity<Page<MessageDto>> getConversation(
            @PathVariable Long otherUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Pageable pageable = PageRequest.of(page, size);
            Page<Message> messages = messageService.getMessagesBetweenUsers(currentUser.getId(), otherUserId, pageable);

            // Mark messages as read when viewing conversation
            messageService.markMessagesAsRead(currentUser.getId(), otherUserId);

            Page<MessageDto> messageDtos = messages.map(this::convertToDto);
            return ResponseEntity.ok(messageDtos);

        } catch (Exception e) {
            log.error("Error in getConversation for user {} with other user {}",
                    SecurityContextHolder.getContext().getAuthentication().getName(),
                    otherUserId, e);
            throw new RuntimeException("Failed to fetch conversation", e);
        }
    }

    private MessageDto convertToDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderFirstName(message.getSender().getFirstName());
        dto.setSenderLastName(message.getSender().getLastName());
        dto.setSenderProfilePicture(message.getSender().getProfilePictureUrl());
        dto.setReceiverId(message.getReceiver().getId());
        dto.setReceiverFirstName(message.getReceiver().getFirstName());
        dto.setReceiverLastName(message.getReceiver().getLastName());
        dto.setReceiverProfilePicture(message.getReceiver().getProfilePictureUrl());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setRead(message.getIsRead());
        return dto;
    }

    private ConversationDto convertToConversationDto(Message message) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User otherUser = message.getSender().getId().equals(currentUser.getId())
                ? message.getReceiver()
                : message.getSender();

        ConversationDto dto = new ConversationDto();
        dto.setConversationId(generateConversationId(currentUser.getId(), otherUser.getId()));
        dto.setOtherUser(convertToUserDto(otherUser));
        dto.setLastMessage(convertToDto(message));
        dto.setUnreadCount(messageService.countUnreadMessagesFromSender(currentUser.getId(), otherUser.getId()));
        dto.setUpdatedAt(message.getCreatedAt());

        return dto;
    }

    private String generateConversationId(Long user1Id, Long user2Id) {
        Long minId = Math.min(user1Id, user2Id);
        Long maxId = Math.max(user1Id, user2Id);
        return minId + "_" + maxId;
    }

    private UserDto convertToUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        return dto;
    }

}