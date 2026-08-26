package com.gamesUP.gamesUP.config;

import com.gamesUP.gamesUP.Service.ServiceImpl.RecommendationService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupGameCatalogSync implements ApplicationRunner {
    private final RecommendationService recommendationService;

    public StartupGameCatalogSync(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Override
    public void run(ApplicationArguments args) {
        recommendationService.syncGameCatalog();
    }
}
