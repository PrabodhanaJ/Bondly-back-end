package com.Bondly.post.dto;

import com.Bondly.post.model.Post;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePostRequest {
    @NotBlank(message = "Content cannot be empty")
    private String content;

    private String mediaUrl;
    private Post.MediaType mediaType = Post.MediaType.NONE;
}