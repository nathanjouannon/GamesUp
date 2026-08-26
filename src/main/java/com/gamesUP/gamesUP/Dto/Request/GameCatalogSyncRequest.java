package com.gamesUP.gamesUP.Dto.Request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GameCatalogSyncRequest {
    private List<GameSyncDto> games;

    public GameCatalogSyncRequest(List<GameSyncDto> games) {
        this.games = games;
    }

}
