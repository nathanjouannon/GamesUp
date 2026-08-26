package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.CreateGameRequest;
import com.gamesUP.gamesUP.Dto.Request.GameSearchRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateGameRequest;
import com.gamesUP.gamesUP.Repository.AuthorRepository;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.PublisherRepository;
import com.gamesUP.gamesUP.Service.IGameService;
import com.gamesUP.gamesUP.entities.Author;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.Publisher;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GameServiceImpl implements IGameService {
    private final GameRepository gameRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;
    private final RecommendationService recommendationService;

    public GameServiceImpl(GameRepository gameRepository, AuthorRepository authorRepository, PublisherRepository publisherRepository, RecommendationService recommendationService) {
        this.gameRepository = gameRepository;
        this.authorRepository = authorRepository;
        this.publisherRepository = publisherRepository;
        this.recommendationService = recommendationService;
    }

    @Override
    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    @Override
    public Game getGameById(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game not found with id: " + gameId));
    }

    @Override
    public List<Game> searchGame(GameSearchRequest request) {
        Specification<Game> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.getName() != null && !request.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + request.getName().toLowerCase() + "%"));
            }

            if (request.getAuthor() != null && !request.getAuthor().isBlank()) {
                predicates.add(cb.like(cb.lower(root.join("author").get("nom")), "%" + request.getAuthor().toLowerCase() + "%"));
            }

            if (request.getGenre() != null) {
                predicates.add(cb.equal(root.get("genre"), request.getGenre()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return gameRepository.findAll(spec);
    }

    @Override
    public Game createGame(CreateGameRequest request) {
        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + request.getAuthorId()));

        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new NotFoundException("Publisher not found with id: " + request.getPublisherId()));

        Game game = new Game();
        game.setName(request.getName());
        game.setAuthor(author);
        game.setGenre(request.getGenre());
        game.setCategory(request.getCategory());
        game.setPublisher(publisher);
        game.setNbInStock(request.getNbInStock());
        game.setPrice(request.getPrice());

        Game newGame = gameRepository.save(game);

        recommendationService.syncGameCatalog();
        return newGame;
    }

    @Override
    public Boolean deleteGame(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game not found with id: " + gameId));

        gameRepository.delete(game);
        recommendationService.syncGameCatalog();
        return true;
    }

    @Override
    public Game updateGame(Long gameId, UpdateGameRequest request) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game not found with id: " + gameId));

        game.setName(request.getName());
        game.setGenre(request.getGenre());
        game.setCategory(request.getCategory());
        game.setNbInStock(request.getNbInStock());
        game.setPrice(request.getPrice());

        Game updatedGame = gameRepository.save(game);
        recommendationService.syncGameCatalog();
        return updatedGame;
    }
}
