package com.gamesUP.gamesUP.controller;

import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void searchGame_byName_shouldReturn200WithMatchingGame() throws Exception {
        mockMvc.perform(get("/api/game/search")
                        .param("name", "mario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Super Mario Odyssey"));
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void searchGame_byGenre_shouldReturn200WithFilteredGames() throws Exception {
        mockMvc.perform(get("/api/game/search")
                        .param("genre", "KIDS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void searchGame_asAdmin_shouldAlsoBeAllowed() throws Exception {
        // Vérifie que "hasAnyRole('CLIENT', 'ADMIN')" autorise bien les deux rôles
        mockMvc.perform(get("/api/game/search")
                        .param("name", "fifa"))
                .andExpect(status().isOk());
    }

    @Test
    void searchGame_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/game/search")
                        .param("name", "mario"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void searchGame_withNoParams_shouldReturnAllGames() throws Exception {
        mockMvc.perform(get("/api/game/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));
    }
}
