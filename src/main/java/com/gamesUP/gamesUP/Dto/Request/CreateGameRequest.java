package com.gamesUP.gamesUP.Dto.Request;

import com.gamesUP.gamesUP.entities.Genre;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateGameRequest {
    @NotNull(message = "le nom ne doit pas être vide")
    private String name;
    @NotNull(message = "l'id de l'auteur doit être donné")
    private Long authorId;
    @NotNull(message = "le genre doit être donné")
    private Genre genre;
    @NotNull(message = "La category doit être donné")
    private String category;
    @NotNull(message = "L'id du publisher doit être donné")
    private Long publisherId;
    @NotNull(message = "Le nombre de jeu en stock doit être donné")
    @Min(value = 0, message = "le nombre de jeu en stock ne peux pas être négatif")
    private Long nbInStock;
    @NotNull(message = "Le prix du jeu doit être donné")
    @Min(value = 0, message = "Le prix ne peut pas être négatif")
    private Double price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
    }

    public Long getNbInStock() {
        return nbInStock;
    }

    public void setNbInStock(Long nbInStock) {
        this.nbInStock = nbInStock;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
