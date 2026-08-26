package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.CreateAdviceRequest;
import com.gamesUP.gamesUP.Repository.AdviceRepository;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.ServiceImpl.AdviceServiceImpl;
import com.gamesUP.gamesUP.entities.Advice;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AdviceServiceTest {
    @Mock
    private AdviceRepository adviceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AdviceServiceImpl adviceService;

    private User user;
    private Game game;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("alice@mail.com");

        game = new Game();
        game.setId(1L);
        game.setName("Death Stranding");
    }

    @Test
    void addAdvice_withValidData_shouldSaveAndReturnAdvice() {
        // Given (Arrange)
        CreateAdviceRequest request = new CreateAdviceRequest(
                5,
                "Super Jeu",
                1L
        );

        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(adviceRepository.save(any(Advice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When (Act)
        Advice result = adviceService.addAdvice(request, userDetails);

        // Then (Assert)
        assertThat(result.getNote()).isEqualTo(5);
        assertThat(result.getComment()).isEqualTo("Super Jeu");
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getGame()).isEqualTo(game);
        verify(adviceRepository, times(1)).save(any(Advice.class));
    }

    @Test
    void addAdvice_withUnknownGame_shouldThrowNotFoundException() {
        // Given
        CreateAdviceRequest request = new CreateAdviceRequest(
                2,
                "top",
                999L
        );
        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> adviceService.addAdvice(request, userDetails))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Game not found");

        verify(adviceRepository, never()).save(any());
    }

    @Test
    void deleteAdvice_whenNotOwner_shouldThrowAccessDenied() {
        // Given
        Advice advice = new Advice();
        advice.setId(10L);
        User owner = new User();
        owner.setId(2L); // différent de user.getId() = 1L
        advice.setUser(owner);

        when(adviceRepository.findById(10L)).thenReturn(Optional.of(advice));
        when(userDetails.getUsername()).thenReturn("alice@mail.com");
        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));

        // When / Then
        assertThatThrownBy(() -> adviceService.deleteAdvice(10L, userDetails))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);

        verify(adviceRepository, never()).delete(any());
    }
}
