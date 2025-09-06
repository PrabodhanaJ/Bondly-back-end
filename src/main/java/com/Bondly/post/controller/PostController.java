package com.Bondly.post.controller;

import com.Bondly.pagination.dto.PagedResponse;
import com.Bondly.pagination.dto.SearchRequest;
import com.Bondly.post.dto.CreatePostRequest;
import com.Bondly.post.dto.PostDto;
import com.Bondly.post.dto.PostFilterRequest;
import com.Bondly.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // Update createPost method
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<PostDto> createPost(
            @RequestPart("post") @Valid CreatePostRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        try {
            PostDto postDto;
            if (file != null && !file.isEmpty()) {
                postDto = postService.createPostWithFile(request, file);
            } else {
                postDto = postService.createPost(request);
            }
            return ResponseEntity.ok(postDto);
        } catch (IOException e) {
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PagedResponse<PostDto>> getUserPosts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PagedResponse<PostDto> posts = postService.getPostsByUserId(userId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/feed")
    public ResponseEntity<PagedResponse<PostDto>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PagedResponse<PostDto> posts = postService.getFeedPosts(pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDto> getPost(@PathVariable Long postId) {
        PostDto postDto = postService.getPostById(postId);
        return ResponseEntity.ok(postDto);
    }

    // Update updatePost method
    @PutMapping(value = "/{postId}", consumes = {"multipart/form-data"})
    public ResponseEntity<PostDto> updatePost(
            @PathVariable Long postId,
            @RequestPart("post") @Valid CreatePostRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        try {
            PostDto postDto;
            if (file != null && !file.isEmpty()) {
                postDto = postService.updatePostWithFile(postId, request, file);
            } else {
                postDto = postService.updatePost(postId, request);
            }
            return ResponseEntity.ok(postDto);
        } catch (IOException e) {
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }
    }


    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        postService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filter")
    public ResponseEntity<PagedResponse<PostDto>> getFilteredPosts(
            @ModelAttribute PostFilterRequest filterRequest) {

        PagedResponse<PostDto> response = postService.getFilteredPosts(filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<PostDto>> searchPosts(
            @ModelAttribute SearchRequest searchRequest) {

        PagedResponse<PostDto> response = postService.searchPosts(searchRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/profile")
    public ResponseEntity<PagedResponse<PostDto>> getUserProfilePosts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PagedResponse<PostDto> posts = postService.getUserPostsForProfile(userId, pageable);
        return ResponseEntity.ok(posts);
    }
}