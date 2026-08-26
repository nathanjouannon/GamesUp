package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.LoginRequest;
import com.gamesUP.gamesUP.Dto.Request.RegisterRequest;
import com.gamesUP.gamesUP.Dto.Response.AuthResponse;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.ServiceImpl.AuthServiceImpl;
import com.gamesUP.gamesUP.Service.ServiceImpl.JwtService;
import com.gamesUP.gamesUP.entities.Role;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.BadRequestException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    // ---------- register ----------

    @Test
    void register_withNewEmail_shouldCreateUserWithClientRoleAndReturnToken() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("Nathan");
        request.setLastname("Test");
        request.setEmail("nathan@mail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("nathan@mail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("fake-jwt-token");

        // When
        AuthResponse response = authService.register(request);

        // Then
        assertThat(response.getToken()).isEqualTo("fake-jwt-token");

        // Vérifie précisément ce qui a été passé à save() grâce à un ArgumentCaptor
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("nathan@mail.com");
        assertThat(savedUser.getPassword()).isEqualTo("hashedPassword"); // jamais en clair !
        assertThat(savedUser.getRole()).isEqualTo(Role.CLIENT); // rôle par défaut
    }

    @Test
    void register_withExistingEmail_shouldThrowBadRequestException() {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setEmail("alice@mail.com");
        request.setPassword("password123");

        User existingUser = new User();
        existingUser.setEmail("alice@mail.com");

        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(existingUser));

        // When / Then
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already in use");

        verify(userRepository, never()).save(any());
        verify(jwtService, never()).generateToken(any());
    }

    // ---------- login ----------

    @Test
    void login_withValidCredentials_shouldReturnToken() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setEmail("alice@mail.com");
        request.setPassword("password123");

        User user = new User();
        user.setEmail("alice@mail.com");
        user.setPassword("hashedPassword");
        user.setRole(Role.CLIENT);

        when(userRepository.findByEmail("alice@mail.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("fake-jwt-token");
        // authenticationManager.authenticate(...) est void-like ici : pas d'exception = succès

        // When
        AuthResponse response = authService.login(request);

        // Then
        assertThat(response.getToken()).isEqualTo("fake-jwt-token");
        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    void login_withInvalidPassword_shouldPropagateBadCredentialsException() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setEmail("alice@mail.com");
        request.setPassword("wrongPassword");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // When / Then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        // Puisque l'authentification échoue, on ne doit jamais générer de token
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_withUnknownEmail_shouldThrowUsernameNotFoundException() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@mail.com");
        request.setPassword("password123");

        // authenticate() réussit ici en simulation (le mock ne lève rien),
        // mais la recherche findByEmail échoue ensuite
        when(userRepository.findByEmail("unknown@mail.com")).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(NotFoundException.class);
    }
}
