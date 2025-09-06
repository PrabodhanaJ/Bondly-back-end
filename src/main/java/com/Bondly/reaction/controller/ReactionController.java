package com.Bondly.reaction.controller;

import com.Bondly.reaction.dto.ReactionDto;
import com.Bondly.reaction.dto.ReactionRequest;
import com.Bondly.reaction.service.ReactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @PostMapping
    public ResponseEntity<?> reactToPost(
            @PathVariable Long postId,
            @Valid @RequestBody ReactionRequest request) {

        ReactionDto reactionDto = reactionService.reactToPost(postId, request);
        if (reactionDto == null) {
            return ResponseEntity.ok().body("Reaction removed");
        }
        return ResponseEntity.ok(reactionDto);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getReactionCount(@PathVariable Long postId) {
        Long count = reactionService.getReactionCount(postId);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeReaction(@PathVariable Long postId) {
        reactionService.removeReaction(postId);
        return ResponseEntity.noContent().build();
    }
}