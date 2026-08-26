package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.CreateGameRequest;
import com.gamesUP.gamesUP.Dto.Request.GameSearchRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateGameRequest;
import com.gamesUP.gamesUP.entities.Game;

import java.util.List;

public interface IGameService {
    List<Game> getAllGames();
    Game getGameById(Long gameId);
    List<Game> searchGame(GameSearchRequest request);
    Game createGame(CreateGameRequest request);
    Boolean deleteGame(Long gameId);
    Game updateGame(Long gameId, UpdateGameRequest request);
}
