package com.Bondly.post.dto;

import com.Bondly.post.model.Post;
import lombok.Data;

@Data
public class PostFilterRequest {
    private Long userId;
    private Post.MediaType mediaType;
    private String timeRange; // "today", "week", "month", "year"
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
    private int page = 0;
    private int size = 10;
}