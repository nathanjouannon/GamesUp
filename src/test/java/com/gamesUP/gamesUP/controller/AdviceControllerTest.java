package com.gamesUP.gamesUP.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesUP.gamesUP.Dto.Request.CreateAdviceRequest;
import com.gamesUP.gamesUP.Service.IAdviceService;
import com.gamesUP.gamesUP.entities.Advice;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AdviceControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean // le service métier reste mocké, seule la couche web+sécurité est réelle
    private IAdviceService adviceService;

    @Test
    @WithMockUser(username = "alice@mail.com", roles = "CLIENT")
    void addAdvice_asClient_shouldReturn200() throws Exception {
        CreateAdviceRequest request = new CreateAdviceRequest(
                5,
                "Top jeu",
                1L
        );

        Advice advice = new Advice();
        advice.setId(1L);
        advice.setNote(5);

        when(adviceService.addAdvice(any(), any())).thenReturn(advice);

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value(5));
    }

    @Test
    @WithMockUser(username = "david@mail.com", roles = "ADMIN")
    void addAdvice_asAdmin_shouldReturn403() throws Exception {
        CreateAdviceRequest request = new CreateAdviceRequest(
                5,
                "Top jeu",
                1L
        );

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void addAdvice_withoutAuth_shouldReturn403() throws Exception {
        CreateAdviceRequest request = new CreateAdviceRequest(
                5,
                "Top jeu",
                1L
        );

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice@mail.com", roles = "CLIENT")
    void addAdvice_withInvalidNote_shouldReturn400() throws Exception {
        CreateAdviceRequest request = new CreateAdviceRequest(
                10,
                "Top jeu",
                1L
        );
        request.setNote(10);
        request.setGameId(1L);

        mockMvc.perform(post("/api/advice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}