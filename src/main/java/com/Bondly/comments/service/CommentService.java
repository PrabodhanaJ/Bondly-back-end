package com.Bondly.comments.service;

import com.Bondly.comments.dto.CommentDto;
import com.Bondly.comments.dto.CreateCommentRequest;
import com.Bondly.comments.model.Comment;
import com.Bondly.comments.repository.CommentRepository;
import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.post.repository.PostRepository;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public CommentDto createComment(Long postId, CreateCommentRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setPost(postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId)));
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);
        return new CommentDto(savedComment);
    }

    @Transactional
    public Page<CommentDto> getCommentsByPostId(Long postId, Pageable pageable) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable)
                .map(CommentDto::new);
    }

    public CommentDto updateComment(Long commentId, CreateCommentRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        if (!comment.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can only update your own comments");
        }

        comment.setContent(request.getContent());
        Comment updatedComment = commentRepository.save(comment);
        return new CommentDto(updatedComment);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        if (!comment.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    public Long getCommentCount(Long postId) {
        return commentRepository.countByPostId(postId);
    }
}