package com.gamesUP.gamesUP.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesUP.gamesUP.Dto.Request.LoginRequest;
import com.gamesUP.gamesUP.Dto.Request.RegisterRequest;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.entities.Role;
import com.gamesUP.gamesUP.entities.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    // ---------- register ----------

    @Test
    @Transactional // rollback auto après le test, ne pollue pas data.sql pour les autres tests
    void register_withNewEmail_shouldReturn200WithTokenAndPersistHashedPassword() throws Exception {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("Nathan");
        request.setLastname("Test");
        request.setEmail("nathan.integration@mail.com");
        request.setPassword("password123");

        // When / Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // Vérifie l'état réel en base
        Optional<User> savedUser = userRepository.findByEmail("nathan.integration@mail.com");
        assertThat(savedUser).isPresent();
        assertThat(savedUser.get().getRole()).isEqualTo(Role.CLIENT); // rôle par défaut
        assertThat(savedUser.get().getPassword()).isNotEqualTo("password123"); // jamais en clair
        assertThat(savedUser.get().getPassword()).startsWith("$2a$"); // format BCrypt réel
    }

    @Test
    @Transactional
    void register_withExistingEmail_shouldReturn400() throws Exception {
        // Given : alice.martin@mail.com existe déjà dans data.sql
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("Alice");
        request.setLastname("Duplicate");
        request.setEmail("alice.martin@mail.com");
        request.setPassword("password123");

        // When / Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_withInvalidEmail_shouldReturn400() throws Exception {
        // Given
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("Nathan");
        request.setLastname("Test");
        request.setEmail("not-an-email"); // format invalide
        request.setPassword("password123");

        // When / Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_withMissingFields_shouldReturn400() throws Exception {
        // Given : requête quasiment vide, viole plusieurs @NotBlank
        RegisterRequest request = new RegisterRequest();
        request.setEmail("incomplete@mail.com");
        // firstname, lastname, password manquants

        // When / Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ---------- login ----------

    @Test
    void login_withValidCredentials_shouldReturn200WithToken() throws Exception {
        // Given : alice.martin@mail.com existe déjà dans data.sql,
        // avec un hash BCrypt correspondant au mot de passe en clair "dummy1234"
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("alice.martin@mail.com");
        loginRequest.setPassword("dummy1234");

        // When / Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void login_withWrongPassword_shouldReturn401() throws Exception {
        // Given
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setFirstname("Wrong");
        registerRequest.setLastname("Password");
        registerRequest.setEmail("wrongpwd.test@mail.com");
        registerRequest.setPassword("correctPassword");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("wrongpwd.test@mail.com");
        loginRequest.setPassword("wrongPassword");

        // When / Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());

        // Nettoyage
        userRepository.findByEmail("wrongpwd.test@mail.com").ifPresent(userRepository::delete);
    }

    @Test
    void login_withUnknownEmail_shouldReturn401() throws Exception {
        // Given
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("does.not.exist@mail.com");
        loginRequest.setPassword("password123");

        // When / Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_withMissingPassword_shouldReturn400() throws Exception {
        // Given : selon les validations sur LoginRequest, si applicable
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("alice.martin@mail.com");
        // password manquant

        // When / Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }
}
