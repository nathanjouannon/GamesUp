package com.gamesUP.gamesUP.Dto.Request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserGameInteractionDto {
    private Long gameId;
    private Double note;
    private Boolean purchased;

    public UserGameInteractionDto(Long gameId, Double note, Boolean purchased) {
        this.gameId = gameId;
        this.note = note;
        this.purchased = purchased;
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }

    public Double getNote() { return note; }
    public void setNote(Double note) { this.note = note; }

    public Boolean getPurchased() { return purchased; }
    public void setPurchased(Boolean purchased) { this.purchased = purchased; }
}
