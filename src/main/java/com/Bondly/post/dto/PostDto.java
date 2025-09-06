package com.Bondly.post.dto;

import com.Bondly.post.model.Post;
import lombok.Data;
import java.time.LocalDateTime;
//
//@Data
//public class PostDto {
//    private Long id;
//    private String content;
//    private String mediaUrl;
//    private Post.MediaType mediaType;
//    private Long userId;
//    private String userFirstName;
//    private String userLastName;
//    private String userProfilePicture;
//    private LocalDateTime createdAt;
//    private LocalDateTime updatedAt;
//    private int reactionCount;
//    private int commentCount;
//
//
//    public PostDto(Post post) {
//        this.id = post.getId();
//        this.content = post.getContent();
//        this.mediaUrl = post.getMediaUrl();
//        this.mediaType = post.getMediaType();
//
//        // Safely handle the User reference (lazy loading)
//        if (post.getUser() != null) {
//            this.userId = post.getUser().getId();
//            this.userFirstName = post.getUser().getFirstName();
//            this.userLastName = post.getUser().getLastName();
//            this.userProfilePicture = post.getUser().getProfilePictureUrl();
//        }
//
//        this.createdAt = post.getCreatedAt();
//        this.updatedAt = post.getUpdatedAt();
//
//        // Safely handle collections to avoid lazy loading issues
////        this.reactionCount = post.getReactions() != null ? post.getReactions().size() : 0;
////        this.commentCount = post.getComments() != null ? post.getComments().size() : 0;
//    }
//}


@Data
public class PostDto {
    private Long id;
    private String content;
    private String mediaUrl;
    private Post.MediaType mediaType;
    private Long userId;
    private String userFirstName;
    private String userLastName;
    private String userProfilePicture;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int reactionCount;
    private int commentCount;

    // Add no-argument constructor
    public PostDto() {
    }

    // Existing constructor
    public PostDto(Post post) {
        this.id = post.getId();
        this.content = post.getContent();
        this.mediaUrl = post.getMediaUrl();
        this.mediaType = post.getMediaType();

        if (post.getUser() != null) {
            this.userId = post.getUser().getId();
            this.userFirstName = post.getUser().getFirstName();
            this.userLastName = post.getUser().getLastName();
            this.userProfilePicture = post.getUser().getProfilePictureUrl();
        }

        this.createdAt = post.getCreatedAt();
        this.updatedAt = post.getUpdatedAt();

        // Don't access lazy-loaded collections
        this.reactionCount = 0;
        this.commentCount = 0;
    }

    // Add setter methods for Long values
    public void setReactionCount(Long count) {
        this.reactionCount = count != null ? count.intValue() : 0;
    }

    public void setCommentCount(Long count) {
        this.commentCount = count != null ? count.intValue() : 0;
    }
}