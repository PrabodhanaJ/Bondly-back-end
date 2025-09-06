package com.Bondly.post.service;

import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.fileUpload.services.FileService;
import com.Bondly.friendReq.repository.FriendshipRepository;
import com.Bondly.friendReq.service.FriendService;
import com.Bondly.message.service.MessageService;
import com.Bondly.pagination.dto.PagedResponse;
import com.Bondly.pagination.dto.SearchRequest;
import com.Bondly.post.dto.CreatePostRequest;
import com.Bondly.post.dto.PostDto;
import com.Bondly.post.dto.PostFilterRequest;
import com.Bondly.post.model.Post;
import com.Bondly.post.repository.PostRepository;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.FileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FileService fileService ;
    private final FriendshipRepository friendshipRepository;
    private final FriendService friendService;
    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    public PostDto createPost(CreatePostRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Post post = new Post();
        post.setContent(request.getContent());
        post.setMediaUrl(request.getMediaUrl());
        post.setMediaType(request.getMediaType());
        post.setUser(user);

        Post savedPost = postRepository.save(post);
        return new PostDto(savedPost);
    }

    public PagedResponse<PostDto> getPostsByUserId(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        Page<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return new PagedResponse<>(posts.map(PostDto::new));
    }

//    @Transactional(readOnly = true)
//    public PagedResponse<PostDto> getFeedPosts(Pageable pageable) {
//        String email = SecurityContextHolder.getContext().getAuthentication().getName();
//        User currentUser = userRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
//
//        List<Long> userIds = getFriendIds();
//        userIds.add(currentUser.getId());
//
//
//        try {
//            // Use a query that fetches all details
//            Page<Post> posts = postRepository.findPostsWithAllDetailsByUserIds(userIds, pageable);
//            return new PagedResponse<>(posts.map(PostDto::new));
//
//        } catch (Exception e) {
//            log.error("Error in getFeedPosts: ", e);
//            throw e;
//        }
//    }

    @Transactional(readOnly = true)
    public PagedResponse<PostDto> getFeedPosts(Pageable pageable) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Long> userIds = getFriendIds();
        userIds.add(currentUser.getId());

        try {
            // Use the repository method that doesn't trigger lazy loading
            Page<Post> posts = postRepository.findPostsByUserIds(userIds, pageable);

            // Convert to DTOs safely
            List<PostDto> postDtos = posts.getContent().stream().map(post -> {
                PostDto dto = new PostDto(); // Now this works with no-arg constructor

                // Set basic properties
                dto.setId(post.getId());
                dto.setContent(post.getContent());
                dto.setMediaUrl(post.getMediaUrl());
                dto.setMediaType(post.getMediaType());

                if (post.getUser() != null) {
                    dto.setUserId(post.getUser().getId());
                    dto.setUserFirstName(post.getUser().getFirstName());
                    dto.setUserLastName(post.getUser().getLastName());
                    dto.setUserProfilePicture(post.getUser().getProfilePictureUrl());
                }

                dto.setCreatedAt(post.getCreatedAt());
                dto.setUpdatedAt(post.getUpdatedAt());

                // Use repository methods to get counts
                Long reactionCount = postRepository.countReactionsByPostId(post.getId());
                Long commentCount = postRepository.countCommentsByPostId(post.getId());

                dto.setReactionCount(reactionCount);
                dto.setCommentCount(commentCount);

                return dto;
            }).collect(Collectors.toList());

            return new PagedResponse<>(new PageImpl<>(postDtos, pageable, posts.getTotalElements()));

        } catch (Exception e) {
            log.error("Error in getFeedPosts: ", e);
            throw e;
        }
    }

    public PostDto getPostById(Long postId) {
        Post post = postRepository.findByIdWithUser(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        return new PostDto(post);
    }

    // Optional: If you need full details with reactions and comments
    public PostDto getPostWithDetails(Long postId) {
        Post post = postRepository.findByIdWithAllDetails(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        return new PostDto(post);
    }

    @Transactional
    public void deletePost(Long postId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // Use the method that fetches user to avoid lazy loading issues
        Post post = postRepository.findByIdWithUser(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        if (!post.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can only delete your own posts");
        }

        postRepository.delete(post);
    }


    public PostDto updatePost(Long postId, CreatePostRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Post post = postRepository.findByIdWithUser(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        if (!post.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can only update your own posts");
        }

        post.setContent(request.getContent());
        post.setMediaUrl(request.getMediaUrl());
        post.setMediaType(request.getMediaType());

        Post updatedPost = postRepository.save(post);
        return new PostDto(updatedPost);
    }
    public PostDto createPostWithFile(CreatePostRequest request, MultipartFile file) throws IOException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        System.out.println("Creating post for user: " + user.getEmail());
        System.out.println("Content: " + request.getContent());
        System.out.println("File: " + (file != null ? file.getOriginalFilename() : "null"));

        Post post = new Post();
        post.setContent(request.getContent());
        post.setUser(user);

        if (file != null && !file.isEmpty()) {
            try{
                String fileUrl = fileService.uploadFile(file);
                post.setMediaUrl(fileUrl);

                // Determine media type from file content type
                String contentType = file.getContentType();
                if (contentType != null) {
                    if (contentType.startsWith("image/")) {
                        post.setMediaType(Post.MediaType.IMAGE);
                    } else if (contentType.startsWith("video/")) {
                        post.setMediaType(Post.MediaType.VIDEO);
                    }
                }
            } catch (Exception e){
                System.out.println("File upload failed: " + e.getMessage());
                throw e;
            }
        } else {
            post.setMediaType(request.getMediaType());
            post.setMediaUrl(request.getMediaUrl());
        }

        try {
            Post savedPost = postRepository.save(post);
            System.out.println("Post saved successfully with ID: " + savedPost.getId());
            return new PostDto(savedPost);
        } catch (Exception e) {
            System.out.println("Post save failed: " + e.getMessage());
            throw e;
        }
    }

    // Update the updatePost method similarly
    public PostDto updatePostWithFile(Long postId, CreatePostRequest request, MultipartFile file) throws IOException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        if (!post.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can only update your own posts");
        }

        post.setContent(request.getContent());

        if (file != null && !file.isEmpty()) {
            // Delete old file if exists
            if (post.getMediaUrl() != null) {
                fileService.deleteFile(post.getMediaUrl());
            }

            String fileUrl = fileService.uploadFile(file);
            post.setMediaUrl(fileUrl);

            String contentType = file.getContentType();
            if (contentType != null) {
                if (contentType.startsWith("image/")) {
                    post.setMediaType(Post.MediaType.IMAGE);
                } else if (contentType.startsWith("video/")) {
                    post.setMediaType(Post.MediaType.VIDEO);
                }
            }
        } else {
            post.setMediaType(request.getMediaType());
            post.setMediaUrl(request.getMediaUrl());
        }

        Post updatedPost = postRepository.save(post);
        return new PostDto(updatedPost);
    }

    private List<Long> getFriendIds() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return friendshipRepository.findFriendIdsByUserId(currentUser.getId());
    }

    public PagedResponse<PostDto> getFilteredPosts(PostFilterRequest filterRequest) {
        LocalDateTime startDate = calculateStartDate(filterRequest.getTimeRange());

        Pageable pageable = createPageable(filterRequest.getPage(), filterRequest.getSize(),
                filterRequest.getSortBy(), filterRequest.getSortDirection());

        Page<Post> posts = postRepository.findFilteredPosts(
                filterRequest.getUserId(),
                filterRequest.getMediaType(),
                startDate,
                pageable
        );

        return new PagedResponse<>(posts.map(PostDto::new));
    }

    public PagedResponse<PostDto> searchPosts(SearchRequest searchRequest) {
        Pageable pageable = createPageable(searchRequest.getPage(), searchRequest.getSize(),
                searchRequest.getSortBy(), searchRequest.getSortDirection());

        Page<Post> posts = postRepository.searchPosts(searchRequest.getQuery(), pageable);
        return new PagedResponse<>(posts.map(PostDto::new));
    }

    private LocalDateTime calculateStartDate(String timeRange) {
        if (timeRange == null) return null;

        return switch (timeRange.toLowerCase()) {
            case "today" -> LocalDateTime.now().minusDays(1);
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            case "year" -> LocalDateTime.now().minusYears(1);
            default -> null;
        };
    }

    private Pageable createPageable(int page, int size, String sortBy, String sortDirection) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, sortBy);
        return PageRequest.of(page, size, sort);
    }

    public PagedResponse<PostDto> getUserPostsForProfile(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        // Check if current user can view these posts
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        boolean canViewPosts = userId.equals(currentUser.getId()) ||
                friendService.areFriends(currentUser.getId(), userId);

        if (!canViewPosts) {
            throw new RuntimeException("You can only view posts from your friends or your own profile");
        }

        Page<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        // Convert to DTOs and manually set counts
        List<PostDto> postDtos = posts.getContent().stream().map(post -> {
            PostDto dto = new PostDto(post);
            // Set counts manually to avoid lazy loading
            dto.setReactionCount(postRepository.countReactionsByPostId(post.getId()));
            dto.setCommentCount(postRepository.countCommentsByPostId(post.getId()));
            return dto;
        }).collect(Collectors.toList());

        return new PagedResponse<>(
                new PageImpl<>(postDtos, pageable, posts.getTotalElements())
        );
    }
}