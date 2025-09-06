package com.Bondly.reaction.repository;

import com.Bondly.reaction.model.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, Long> {
    Optional<Reaction> findByPostIdAndUserId(Long postId, Long userId);

    @Query("SELECT COUNT(r) FROM Reaction r WHERE r.post.id = :postId")
    Long countByPostId(@Param("postId") Long postId);

    @Query("SELECT COUNT(r) FROM Reaction r WHERE r.post.id = :postId AND r.type = :type")
    Long countByPostIdAndType(@Param("postId") Long postId, @Param("type") Reaction.ReactionType type);

    void deleteByPostIdAndUserId(Long postId, Long userId);
}