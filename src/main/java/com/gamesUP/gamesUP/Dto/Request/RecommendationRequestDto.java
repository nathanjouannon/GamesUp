package com.gamesUP.gamesUP.Dto.Request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RecommendationRequestDto {
    private Long userId;
    private List<UserGameInteractionDto> interactions;

    public RecommendationRequestDto(Long userId, List<UserGameInteractionDto> interactions) {
        this.userId = userId;
        this.interactions = interactions;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public List<UserGameInteractionDto> getInteractions() { return interactions; }
    public void setInteractions(List<UserGameInteractionDto> interactions) { this.interactions = interactions; }
}
