package com.Bondly.reaction.dto;

import com.Bondly.reaction.model.Reaction;
import lombok.Data;

@Data
public class ReactionRequest {
    private Reaction.ReactionType type;
}