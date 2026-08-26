package com.gamesUP.gamesUP.Dto.Request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateAdviceRequest {
    @Min(value = 1, message = "La note doit être au minimum 1")
    @Max(value = 5, message = "La note doit être au maximum 5")
    private int note;

    @NotBlank(message = "Le commentaire est obligatoire")
    private String comment;

    @NotNull(message = "L'id du jeu est obligatoire")
    private Long gameId;

    public int getNote() {
        return note;
    }

    public void setNote(int note) {
        this.note = note;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }


    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public CreateAdviceRequest(int note, String comment, Long gameId) {
        this.note = note;
        this.comment = comment;
        this.gameId = gameId;
    }
}
