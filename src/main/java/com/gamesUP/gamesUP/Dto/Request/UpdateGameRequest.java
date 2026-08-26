package com.gamesUP.gamesUP.Dto.Request;

import com.gamesUP.gamesUP.entities.Genre;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

public class UpdateGameRequest {
    @NotNull(message = "le nom ne peut pas être null")
    private String name;
    @NotNull(message = "Le genre ne peut pas être null")
    private Genre genre;
    @NotNull(message = "La catégory ne peut pas être null")
    private String category;
    @NotNull(message = "Le nombre en stock ne peut être vide")
    @Min(value = 0, message = "Les stock ne peuvent pas être négatif")
    private Long nbInStock;
    @NotNull(message = "Le prix ne peut être vide")
    @Min(value = 0, message = "Le prix ne peuvent pas être négatif")
    private Double price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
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
