package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.entities.Game;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface IRecommendationService {
    void syncGameCatalog();
    List<Game> getRecommendation(UserDetails userDetails);
}
