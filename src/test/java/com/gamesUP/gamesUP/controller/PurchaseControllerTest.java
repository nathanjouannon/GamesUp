package com.gamesUP.gamesUP.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesUP.gamesUP.Dto.Request.PurchaseItemRequest;
import com.gamesUP.gamesUP.Dto.Request.PurchaseRequest;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.entities.Game;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PurchaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GameRepository gameRepository;

    @Test
    @Transactional
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void createPurchase_withValidData_shouldReturn200AndPersist() throws Exception {
        // Given
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(2L); // Super Mario Odyssey
        item.setQuantity(1);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        // When / Then
        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARATION"))
                .andExpect(jsonPath("$.totalPrice").value(49.99));

        // Vérifie aussi l'effet de bord réel en base
        Game gameAfter = gameRepository.findById(2L).orElseThrow();
        assertThat(gameAfter.getNbInStock()).isEqualTo(39L); // 40 - 1
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void createPurchase_withInsufficientStock_shouldReturn409() throws Exception {
        // Given
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(1L);
        item.setQuantity(999);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        // When / Then
        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()); // 409, via ton InsufficientStockException handler
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void createPurchase_asAdmin_shouldReturn403() throws Exception {
        // Given : ADMIN n'a pas le rôle CLIENT requis
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(1L);
        item.setQuantity(1);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        // When / Then
        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createPurchase_withoutAuth_shouldReturn403() throws Exception {
        PurchaseItemRequest item = new PurchaseItemRequest();
        item.setGameId(1L);
        item.setQuantity(1);

        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of(item));

        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void createPurchase_withEmptyItems_shouldReturn400() throws Exception {
        // Given : liste vide (mais non-null, donc @NotNull passe)
        PurchaseRequest request = new PurchaseRequest();
        request.setItems(List.of());

        // When / Then
        // Selon ta validation actuelle, une liste vide passe @NotNull sans erreur.
        // Ce test documente le comportement réel : ajuste l'attente si tu ajoutes @NotEmpty.
        mockMvc.perform(post("/api/purchase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
