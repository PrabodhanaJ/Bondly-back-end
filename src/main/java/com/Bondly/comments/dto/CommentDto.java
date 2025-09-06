package com.Bondly.comments.dto;

import com.Bondly.comments.model.Comment;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDto {
    private Long id;
    private String content;
    private Long postId;
    private Long userId;
    private String userFirstName;
    private String userLastName;
    private String userProfilePicture;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CommentDto(Comment comment) {
        this.id = comment.getId();
        this.content = comment.getContent();
        this.postId = comment.getPost().getId();
        this.userId = comment.getUser().getId();
        this.userFirstName = comment.getUser().getFirstName();
        this.userLastName = comment.getUser().getLastName();
        this.userProfilePicture = comment.getUser().getProfilePictureUrl();
        this.createdAt = comment.getCreatedAt();
        this.updatedAt = comment.getUpdatedAt();
    }
}