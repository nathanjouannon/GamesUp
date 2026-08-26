package com.gamesUP.gamesUP.Service;
import com.gamesUP.gamesUP.Dto.Request.CreateGameRequest;
import com.gamesUP.gamesUP.Repository.AuthorRepository;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.PublisherRepository;
import com.gamesUP.gamesUP.Service.ServiceImpl.GameServiceImpl;
import com.gamesUP.gamesUP.entities.*;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @InjectMocks
    private GameServiceImpl gameService;

    @Test
    void createGame_withValidAuthorAndPublisher_shouldSaveAndReturnGame() {
        // Given
        CreateGameRequest request = new CreateGameRequest();
        request.setName("Zelda");
        request.setAuthorId(1L);
        request.setPublisherId(1L);
        request.setGenre(Genre.FAMMILLY);
        request.setCategory("Aventure");
        request.setNbInStock(10L);
        request.setPrice(59.99);

        Author author = new Author();
        author.setId(1L);

        Publisher publisher = new Publisher();
        publisher.setId(1L);

        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(publisher));
        when(gameRepository.save(any(Game.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Game result = gameService.createGame(request);

        // Then
        assertThat(result.getName()).isEqualTo("Zelda");
        assertThat(result.getAuthor()).isEqualTo(author);
        assertThat(result.getPublisher()).isEqualTo(publisher);
        assertThat(result.getPrice()).isEqualTo(59.99);
    }

    @Test
    void createGame_withUnknownAuthor_shouldThrowNotFoundException() {
        // Given
        CreateGameRequest request = new CreateGameRequest();
        request.setAuthorId(999L);

        when(authorRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> gameService.createGame(request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Author not found");
    }

    @Test
    void getGameById_withExistingId_shouldReturnGame() {
        // Given
        Game game = new Game();
        game.setId(1L);
        game.setName("Death Stranding");

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));

        // When
        Game result = gameService.getGameById(1L);

        // Then
        assertThat(result.getName()).isEqualTo("Death Stranding");
    }

    @Test
    void getGameById_withUnknownId_shouldThrowNotFoundException() {
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.getGameById(999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteGame_withExistingId_shouldDeleteAndReturnTrue() {
        // Given
        Game game = new Game();
        game.setId(1L);

        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));

        // When
        Boolean result = gameService.deleteGame(1L);

        // Then
        assertThat(result).isTrue();
    }
}
