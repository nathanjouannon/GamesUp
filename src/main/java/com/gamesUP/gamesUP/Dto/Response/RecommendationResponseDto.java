package com.gamesUP.gamesUP.Dto.Response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RecommendationResponseDto {
    private List<GameRecommendationDto> recommendations;

    public List<GameRecommendationDto> getRecommendations() { return recommendations; }
    public void setRecommendations(List<GameRecommendationDto> recommendations) { this.recommendations = recommendations; }
}
