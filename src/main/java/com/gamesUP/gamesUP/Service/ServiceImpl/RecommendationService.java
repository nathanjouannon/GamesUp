package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.GameCatalogSyncRequest;
import com.gamesUP.gamesUP.Dto.Request.GameSyncDto;
import com.gamesUP.gamesUP.Dto.Request.RecommendationRequestDto;
import com.gamesUP.gamesUP.Dto.Request.UserGameInteractionDto;
import com.gamesUP.gamesUP.Dto.Response.GameRecommendationDto;
import com.gamesUP.gamesUP.Dto.Response.RecommendationResponseDto;
import com.gamesUP.gamesUP.Repository.AdviceRepository;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.PurchaseRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.IRecommendationService;
import com.gamesUP.gamesUP.entities.*;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import com.gamesUP.gamesUP.exceptions.RecommendationServiceUnvailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService implements IRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final GameRepository gameRepository;
    private final AdviceRepository adviceRepository;
    private final PurchaseRepository purchaseRepository;
    private final UserRepository userRepository;
    private final RestClient restClient;

    public RecommendationService(
            GameRepository gameRepository,
            AdviceRepository adviceRepository,
            PurchaseRepository purchaseRepository,
            UserRepository userRepository,
            RestClient recommendationRestClient
            ) {
        this.gameRepository = gameRepository;
        this.restClient = recommendationRestClient;
        this.adviceRepository = adviceRepository;
        this.purchaseRepository = purchaseRepository;
        this.userRepository = userRepository;
    }

    public void syncGameCatalog() {
        List<Game> games = gameRepository.findAll();

        List<GameSyncDto> gameDtos = games.stream()
                .map(g -> new GameSyncDto(
                        g.getId(),
                        g.getName(),
                        g.getGenre().name(),
                        g.getCategory(),
                        g.getAuthor() != null ? g.getAuthor().getId() : null,
                        g.getPublisher() != null ? g.getPublisher().getId() : null,
                        g.getPrice()
                ))
                .toList();

        try {
            restClient.post()
                    .uri("/games/sync")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new GameCatalogSyncRequest(gameDtos))
                    .retrieve()
                    .toBodilessEntity();

            log.info("Synchronisation du catalogue de {} jeux vers l'API de recommandation réussie", gameDtos.size());
        } catch (Exception e) {
            log.error("Échec de la synchronisation du catalogue vers l'API de recommandation : {}", e.getMessage());
            // On ne relance pas l'exception : un échec de sync ne doit pas empêcher
            // Spring Boot de démarrer normalement.
        }
    }

    @Override
    public List<Game> getRecommendation(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));

        List<UserGameInteractionDto> interactions = buildInteractions(user);
        RecommendationRequestDto request = new RecommendationRequestDto(user.getId(), interactions);

        RecommendationResponseDto response;
        try {
            response = restClient.post()
                    .uri("/recommendations/")
                    .body(request)
                    .retrieve()
                    .body(RecommendationResponseDto.class);
        } catch (Exception e) {
            throw new RecommendationServiceUnvailableException(
                    "Le service de recommandation est momentanément indisponible");
        }

        if (response == null || response.getRecommendations() == null) {
            return List.of();
        }

        List<Long> recommendedIds = response.getRecommendations().stream()
                .map(GameRecommendationDto::getGameId)
                .toList();

        Map<Long, Game> gamesById = gameRepository.findAllById(recommendedIds).stream()
                .collect(Collectors.toMap(Game::getId, g -> g));

        // Préserve l'ordre de pertinence renvoyé par le modèle (le premier = le plus similaire)
        return recommendedIds.stream()
                .map(gamesById::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private List<UserGameInteractionDto> buildInteractions(User user) {
        Map<Long, UserGameInteractionDto> interactionsByGameId = new HashMap<>();

        // Priorité aux notes explicites (Advice)
        List<Advice> userAdvices = adviceRepository.findByUserId(user.getId());
        for (Advice advice : userAdvices) {
            Long gameId = advice.getGame().getId();
            interactionsByGameId.put(gameId, new UserGameInteractionDto(gameId, (double) advice.getNote(), true));
        }

        // Complète avec les achats sans note explicite (signal implicite)
        List<Purchase> userPurchases = purchaseRepository.findByUserId(user.getId())
                .orElse(List.of());

        for (Purchase purchase : userPurchases) {
            for (PurchaseItem item : purchase.getPurchases()) {
                Long gameId = item.getGame().getId();
                interactionsByGameId.computeIfAbsent(gameId, id -> new UserGameInteractionDto(id, null, true));
            }
        }

        return new ArrayList<>(interactionsByGameId.values());
    }
}
