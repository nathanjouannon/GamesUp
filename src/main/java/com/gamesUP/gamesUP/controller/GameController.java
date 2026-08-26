package com.gamesUP.gamesUP.controller;

import java.util.List;

import com.gamesUP.gamesUP.Dto.Request.CreateGameRequest;
import com.gamesUP.gamesUP.Dto.Request.GameSearchRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateGameRequest;
import com.gamesUP.gamesUP.Service.IGameService;
import com.gamesUP.gamesUP.Service.IRecommendationService;
import com.gamesUP.gamesUP.entities.Genre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.gamesUP.gamesUP.entities.Game;

@RestController
@RequestMapping("/api/game")
public class GameController {

    @Autowired
    private IGameService gameService;
    @Autowired
    private IRecommendationService recommendationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public List<Game> getAllGames() {
        return gameService.getAllGames();
    }

    @GetMapping("/{gameId}")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public Game getGameById(@PathVariable Long gameId) {
        return gameService.getGameById(gameId);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public List<Game> searchGame(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Genre genre
    ) {
        GameSearchRequest request = new GameSearchRequest();
        request.setName(name);
        request.setSearchAuthor(author);
        request.setGenre(genre);
        return gameService.searchGame(request);
    }

    @GetMapping("/recommendation")
    @PreAuthorize("hasRole('CLIENT')")
    public List<Game> getRecommendation(@AuthenticationPrincipal UserDetails userDetails) {
        return recommendationService.getRecommendation(userDetails);
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Game createGame(@RequestBody CreateGameRequest request) {
        return gameService.createGame(request);
    }

    @DeleteMapping("/{gameId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean delete(@PathVariable Long gameId) {
        return gameService.deleteGame(gameId);
    }

    @PatchMapping("/{gameId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Game updateGame(@PathVariable Long gameId, @RequestBody UpdateGameRequest request) {
        return gameService.updateGame(gameId, request);
    }
}