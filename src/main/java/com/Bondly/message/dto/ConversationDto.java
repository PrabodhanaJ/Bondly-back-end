package com.Bondly.message.dto;

import com.Bondly.user.dto.UserDto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationDto {
    private String conversationId;
    private UserDto otherUser;
    private MessageDto lastMessage;
    private Long unreadCount;
    private LocalDateTime updatedAt;
}