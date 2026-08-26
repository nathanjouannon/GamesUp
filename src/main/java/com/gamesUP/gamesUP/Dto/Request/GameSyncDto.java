package com.gamesUP.gamesUP.Dto.Request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GameSyncDto {
    private Long gameId;
    private String name;
    private String genre;
    private String category;
    private Long authorId;
    private Long publisherId;
    private Double price;

    public GameSyncDto(Long gameId, String name, String genre, String category, Long authorId, Long publisherId, Double price) {
        this.gameId = gameId;
        this.name = name;
        this.genre = genre;
        this.category = category;
        this.authorId = authorId;
        this.publisherId = publisherId;
        this.price = price;
    }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
