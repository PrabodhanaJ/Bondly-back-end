package com.Bondly.post.repository;

import com.Bondly.post.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

//    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
//    Page<Post> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

//    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.user.id IN :userIds ORDER BY p.createdAt DESC")
//    Page<Post> findPostsByUserIds(@Param("userIds") List<Long> userIds, Pageable pageable);

    @Query("SELECT p FROM Post p " +
            "JOIN FETCH p.user " +
            "WHERE p.user.id IN :userIds ORDER BY p.createdAt DESC")
    Page<Post> findPostsByUserIds(@Param("userIds") List<Long> userIds, Pageable pageable);

//    @Query("SELECT p FROM Post p " +
//            "JOIN FETCH p.user " +
//            "LEFT JOIN FETCH p.reactions " +
//            "LEFT JOIN FETCH p.comments " +
//            "WHERE p.user.id IN :userIds ORDER BY p.createdAt DESC")
//    Page<Post> findPostsWithAllDetailsByUserIds(@Param("userIds") List<Long> userIds, Pageable pageable);

    // In PostRepository
    @Query("SELECT p FROM Post p " +
            "JOIN FETCH p.user " +
            "LEFT JOIN FETCH p.reactions " +
            "LEFT JOIN FETCH p.comments " +
            "WHERE p.user.id IN :userIds ORDER BY p.createdAt DESC")
    Page<Post> findPostsWithAllDetailsByUserIds(@Param("userIds") List<Long> userIds, Pageable pageable);

    @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.id = :postId")
    Optional<Post> findByIdWithUser(@Param("postId") Long postId);

    @Query("SELECT p FROM Post p JOIN FETCH p.user LEFT JOIN FETCH p.reactions LEFT JOIN FETCH p.comments WHERE p.id = :postId")
    Optional<Post> findByIdWithAllDetails(@Param("postId") Long postId);

    // Add these methods
    @Query("SELECT p FROM Post p WHERE " +
            "(:userId IS NULL OR p.user.id = :userId) AND " +
            "(:mediaType IS NULL OR p.mediaType = :mediaType) AND " +
            "(:startDate IS NULL OR p.createdAt >= :startDate) " +
            "ORDER BY p.createdAt DESC")
    Page<Post> findFilteredPosts(
            @Param("userId") Long userId,
            @Param("mediaType") Post.MediaType mediaType,
            @Param("startDate") LocalDateTime startDate,
            Pageable pageable);

    @Query("SELECT p FROM Post p WHERE " +
            "LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.user.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.user.lastName) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "ORDER BY p.createdAt DESC")
    Page<Post> searchPosts(@Param("query") String query, Pageable pageable);

    List<Post> findByUserId(Long userId);

    @Query("SELECT p, " +
            "(SELECT COUNT(r) FROM Reaction r WHERE r.post = p) as reactionCount, " +
            "(SELECT COUNT(c) FROM Comment c WHERE c.post = p) as commentCount " +
            "FROM Post p JOIN FETCH p.user " +
            "WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    Page<Object[]> findPostsWithCountsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT p FROM Post p " +
            "JOIN FETCH p.user " +
            "LEFT JOIN FETCH p.reactions " +  // Add this
            "LEFT JOIN FETCH p.comments " +   // Add this
            "WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    Page<Post> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

//    @Query("SELECT COUNT(r) FROM Reaction r WHERE r.post.id = :postId")
//    int countReactionsByPostId(@Param("postId") Long postId);
//
//    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.id = :postId")
//    int countCommentsByPostId(@Param("postId") Long postId);

    @Query("SELECT COUNT(r) FROM Reaction r WHERE r.post.id = :postId")
    Long countReactionsByPostId(@Param("postId") Long postId);

    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.id = :postId")
    Long countCommentsByPostId(@Param("postId") Long postId);

}