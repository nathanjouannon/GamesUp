package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.GameSearchRequest;
import com.gamesUP.gamesUP.Service.ServiceImpl.GameServiceImpl;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.Genre;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class GameServiceIntegrationTest {

    @Autowired
    private GameServiceImpl gameService;

    // ---------- searchGame ----------

    @Test
    void searchGame_byNamePartial_shouldReturnMatchingGames() {
        // Given : "data.sql" contient "Death Stranding"
        GameSearchRequest request = new GameSearchRequest();
        request.setName("stranding"); // recherche insensible à la casse, partielle

        // When
        List<Game> result = gameService.searchGame(request);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Death Stranding");
    }

    @Test
    void searchGame_byGenre_shouldReturnOnlyMatchingGenre() {
        // Given : data.sql contient plusieurs jeux KIDS (Just Dance, Animal Crossing)
        GameSearchRequest request = new GameSearchRequest();
        request.setGenre(Genre.KIDS);

        // When
        List<Game> result = gameService.searchGame(request);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(game -> game.getGenre() == Genre.KIDS);
    }

    @Test
    void searchGame_byAuthor_shouldReturnMatchingGames() {
        // Given : data.sql -> Author "Hideo Kojima" est l'auteur de "Death Stranding"
        GameSearchRequest request = new GameSearchRequest();
        request.setSearchAuthor("kojima"); // insensible à la casse, partiel

        // When
        List<Game> result = gameService.searchGame(request);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Death Stranding");
    }

    @Test
    void searchGame_combiningMultipleCriteria_shouldApplyAllFilters() {
        // Given : recherche combinée nom + genre, un seul jeu doit matcher
        GameSearchRequest request = new GameSearchRequest();
        request.setName("mario");
        request.setGenre(Genre.FAMMILLY);

        // When
        List<Game> result = gameService.searchGame(request);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Super Mario Odyssey");
    }

    @Test
    void searchGame_withNoCriteria_shouldReturnAllGames() {
        // Given : aucun filtre renseigné
        GameSearchRequest request = new GameSearchRequest();

        // When
        List<Game> result = gameService.searchGame(request);

        // Then : data.sql contient 6 jeux au total
        assertThat(result).hasSize(6);
    }

    @Test
    void searchGame_withNoMatch_shouldReturnEmptyList() {
        // Given
        GameSearchRequest request = new GameSearchRequest();
        request.setName("jeu inexistant xyz");

        // When
        List<Game> result = gameService.searchGame(request);

        // Then
        assertThat(result).isEmpty();
    }

}
