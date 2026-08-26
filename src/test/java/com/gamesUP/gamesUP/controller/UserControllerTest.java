package com.gamesUP.gamesUP.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesUP.gamesUP.Dto.Request.UpdateAccountRequest;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.entities.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    // ---------- updateUserRole ----------

    @Test
    @Transactional
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void updateUserRole_asAdmin_shouldReturn200AndPersistNewRole() throws Exception {
        // Given : claire.petit@mail.com (id=3 dans data.sql) est CLIENT
        mockMvc.perform(patch("/api/user/role/ADMIN/user/3"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Then : vérifie le vrai changement en base
        User updated = userRepository.findById(3L).orElseThrow();
        assertThat(updated.getRole().name()).isEqualTo("ADMIN");
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void updateUserRole_asClient_shouldReturn403() throws Exception {
        mockMvc.perform(patch("/api/user/role/ADMIN/user/3"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateUserRole_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(patch("/api/user/role/ADMIN/user/3"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void updateUserRole_withUnknownUserId_shouldReturn404() throws Exception {
        mockMvc.perform(patch("/api/user/role/ADMIN/user/999"))
                .andExpect(status().isNotFound());
    }

    // ---------- updateAccount ----------

    @Test
    @Transactional
    @WithMockUser(username = "bob.durand@mail.com", roles = "CLIENT")
    void updateAccount_withValidData_shouldReturn200AndUpdatedDto() throws Exception {
        // Given
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setFirstname("Robert");
        request.setLastname("Durand");
        request.setEmail("bob.durand@mail.com"); // email inchangé

        // When / Then
        mockMvc.perform(patch("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstname").value("Robert"));

        User updated = userRepository.findByEmail("bob.durand@mail.com").orElseThrow();
        assertThat(updated.getFirstname()).isEqualTo("Robert");
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob.durand@mail.com", roles = "CLIENT")
    void updateAccount_withEmailAlreadyTaken_shouldReturn400() throws Exception {
        // Given : alice.martin@mail.com est déjà pris par un autre utilisateur
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setFirstname("Bob");
        request.setLastname("Durand");
        request.setEmail("alice.martin@mail.com");

        // When / Then
        mockMvc.perform(patch("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "bob.durand@mail.com", roles = "CLIENT")
    void updateAccount_withInvalidEmail_shouldReturn400() throws Exception {
        // Given
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setFirstname("Bob");
        request.setLastname("Durand");
        request.setEmail("not-an-email");

        // When / Then
        mockMvc.perform(patch("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void updateAccount_asAdmin_shouldReturn403() throws Exception {
        // Given : seul CLIENT est autorisé
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setFirstname("David");
        request.setLastname("Admin");
        request.setEmail("david.admin@mail.com");

        // When / Then
        mockMvc.perform(patch("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateAccount_withoutAuth_shouldReturn403() throws Exception {
        UpdateAccountRequest request = new UpdateAccountRequest();
        request.setFirstname("Bob");
        request.setLastname("Durand");
        request.setEmail("bob.durand@mail.com");

        mockMvc.perform(patch("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ---------- deleteAccount ----------

    @Test
    @Transactional
    @WithMockUser(username = "claire.petit@mail.com", roles = "CLIENT")
    void deleteAccount_asOwner_shouldReturn200AndSoftDeleteInDatabase() throws Exception {
        mockMvc.perform(delete("/api/user"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        User deleted = userRepository.findByEmail("claire.petit@mail.com").orElseThrow();
        assertThat(deleted.getDeleted()).isTrue();
    }

    @Test
    void deleteAccount_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/user"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void deleteAccount_asAdmin_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/user"))
                .andExpect(status().isForbidden());
    }
}
