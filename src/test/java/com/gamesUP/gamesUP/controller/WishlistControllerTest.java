package com.gamesUP.gamesUP.controller;

import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Repository.WishListRepository;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.entities.Wishlist;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class WishlistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WishListRepository wishlistRepository;

    // ---------- addWishGame ----------

    @Test
    @Transactional
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void addWishGame_withExistingWishlist_shouldReturn200AndAddGame() throws Exception {
        // Given : alice.martin (id=1) a déjà une wishlist (id=1) dans data.sql,
        // contenant déjà les jeux id=3 et id=5. On ajoute le jeu id=4.
        mockMvc.perform(post("/api/wish/4"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Then
        User alice = userRepository.findByEmail("alice.martin@mail.com").orElseThrow();
        Wishlist wishlist = alice.getWishList();
        assertThat(wishlist.getWishes()).extracting("id").contains(4L);
    }

    @Test
    @Transactional
    @WithMockUser(username = "claire.petit@mail.com", roles = "CLIENT")
    void addWishGame_withoutExistingWishlist_shouldCreateOneAndAddGame() throws Exception {
        // Given : claire.petit (id=3) n'a PAS de wishlist dans data.sql (wishlist_id = NULL)
        mockMvc.perform(post("/api/wish/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Then : une wishlist a bien été créée automatiquement
        User claire = userRepository.findByEmail("claire.petit@mail.com").orElseThrow();
        assertThat(claire.getWishList()).isNotNull();
        assertThat(claire.getWishList().getWishes()).extracting("id").containsExactly(2L);
    }

    @Test
    @Transactional
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void addWishGame_withUnknownGame_shouldReturn404() throws Exception {
        mockMvc.perform(post("/api/wish/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addWishGame_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/wish/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "david.admin@mail.com", roles = "ADMIN")
    void addWishGame_asAdmin_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/wish/1"))
                .andExpect(status().isForbidden());
    }

    // ---------- getWishList ----------

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void getWishList_withExistingWishlist_shouldReturn200WithGames() throws Exception {
        // Given : alice.martin a une wishlist avec les jeux id=3 et id=5
        mockMvc.perform(get("/api/wish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishes", hasSize(2)));
    }

    @Test
    @WithMockUser(username = "claire.petit@mail.com", roles = "CLIENT")
    void getWishList_withoutExistingWishlist_shouldReturn404() throws Exception {
        // Given : claire.petit n'a pas de wishlist
        mockMvc.perform(get("/api/wish"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getWishList_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/wish"))
                .andExpect(status().isForbidden());
    }

    // ---------- deleteWish ----------

    @Test
    @Transactional
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void deleteWish_withGameInWishlist_shouldReturn200AndRemoveGame() throws Exception {
        // Given : alice.martin a le jeu id=3 dans sa wishlist
        mockMvc.perform(delete("/api/wish/3"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Then
        User alice = userRepository.findByEmail("alice.martin@mail.com").orElseThrow();
        assertThat(alice.getWishList().getWishes()).extracting("id").doesNotContain(3L);
    }

    @Test
    @WithMockUser(username = "alice.martin@mail.com", roles = "CLIENT")
    void deleteWish_withGameNotInWishlist_shouldReturn404() throws Exception {
        // Given : alice.martin n'a pas le jeu id=1 dans sa wishlist
        mockMvc.perform(delete("/api/wish/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "claire.petit@mail.com", roles = "CLIENT")
    void deleteWish_withoutExistingWishlist_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/api/wish/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteWish_withoutAuth_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/wish/3"))
                .andExpect(status().isForbidden());
    }
}
