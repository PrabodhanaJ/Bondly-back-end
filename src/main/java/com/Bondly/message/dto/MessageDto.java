package com.Bondly.message.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageDto {
    private Long id;
    private String content;
    private Long senderId;
    private String senderFirstName;
    private String senderLastName;
    private String senderProfilePicture;
    private Long receiverId;
    private String receiverFirstName;
    private String receiverLastName;
    private String receiverProfilePicture;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    private Boolean read;
}