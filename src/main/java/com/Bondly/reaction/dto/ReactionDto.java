package com.Bondly.reaction.dto;


import com.Bondly.reaction.model.Reaction;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReactionDto {
    private Long id;
    private Reaction.ReactionType type;
    private Long postId;
    private Long userId;
    private String userFirstName;
    private String userLastName;
    private String userProfilePicture;
    private LocalDateTime createdAt;

    public ReactionDto(Reaction reaction) {
        this.id = reaction.getId();
        this.type = reaction.getType();
        this.postId = reaction.getPost().getId();
        this.userId = reaction.getUser().getId();
        this.userFirstName = reaction.getUser().getFirstName();
        this.userLastName = reaction.getUser().getLastName();
        this.userProfilePicture = reaction.getUser().getProfilePictureUrl();
        this.createdAt = reaction.getCreatedAt();
    }
}