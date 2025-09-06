package com.Bondly.friendReq.dto;

import com.Bondly.friendReq.model.FriendRequest;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FriendRequestDto {
    private Long id;
    private Long senderId;
    private String senderFirstName;
    private String senderLastName;
    private String senderProfilePicture;
    private Long receiverId;
    private String receiverFirstName;
    private String receiverLastName;
    private String receiverProfilePicture;
    private FriendRequest.Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FriendRequestDto(FriendRequest friendRequest) {
        this.id = friendRequest.getId();
        this.senderId = friendRequest.getSender().getId();
        this.senderFirstName = friendRequest.getSender().getFirstName();
        this.senderLastName = friendRequest.getSender().getLastName();
        this.senderProfilePicture = friendRequest.getSender().getProfilePictureUrl();
        this.receiverId = friendRequest.getReceiver().getId();
        this.receiverFirstName = friendRequest.getReceiver().getFirstName();
        this.receiverLastName = friendRequest.getReceiver().getLastName();
        this.receiverProfilePicture = friendRequest.getReceiver().getProfilePictureUrl();
        this.status = friendRequest.getStatus();
        this.createdAt = friendRequest.getCreatedAt();
        this.updatedAt = friendRequest.getUpdatedAt();
    }
}