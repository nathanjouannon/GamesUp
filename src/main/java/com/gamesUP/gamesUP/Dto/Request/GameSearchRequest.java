package com.gamesUP.gamesUP.Dto.Request;

import com.gamesUP.gamesUP.entities.Genre;

public class GameSearchRequest {
    private String author;
    private String name;
    private Genre genre;

    public String getAuthor() {
        return author;
    }

    public void setSearchAuthor(String author) {
        this.author = author;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }
}
