package com.Bondly.reaction.service;

import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.post.repository.PostRepository;
import com.Bondly.reaction.dto.ReactionDto;
import com.Bondly.reaction.dto.ReactionRequest;
import com.Bondly.reaction.model.Reaction;
import com.Bondly.reaction.repository.ReactionRepository;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReactionDto reactToPost(Long postId, ReactionRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if post exists
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        Optional<Reaction> existingReaction = reactionRepository.findByPostIdAndUserId(postId, user.getId());

        if (existingReaction.isPresent()) {
            Reaction reaction = existingReaction.get();
            if (reaction.getType() == request.getType()) {
                // Same reaction type - remove the reaction
                reactionRepository.delete(reaction);
                return null;
            } else {
                // Different reaction type - update it
                reaction.setType(request.getType());
                Reaction updatedReaction = reactionRepository.save(reaction);
                return new ReactionDto(updatedReaction);
            }
        } else {
            // New reaction
            Reaction reaction = new Reaction();
            reaction.setType(request.getType());
            reaction.setPost(postRepository.getReferenceById(postId));
            reaction.setUser(user);

            Reaction savedReaction = reactionRepository.save(reaction);
            return new ReactionDto(savedReaction);
        }
    }

    public Long getReactionCount(Long postId) {
        return reactionRepository.countByPostId(postId);
    }

    public void removeReaction(Long postId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        reactionRepository.deleteByPostIdAndUserId(postId, user.getId());
    }
}