package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.CreateAdviceRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateAdviceRequest;
import com.gamesUP.gamesUP.Repository.AdviceRepository;
import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.IAdviceService;
import com.gamesUP.gamesUP.entities.Advice;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.springframework.cglib.core.Local;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdviceServiceImpl implements IAdviceService {

    private final AdviceRepository adviceRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public AdviceServiceImpl(AdviceRepository adviceRepository, UserRepository userRepository, GameRepository gameRepository) {
        this.adviceRepository = adviceRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
    }

    @Override
    public Advice addAdvice(CreateAdviceRequest request, UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        Game game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new NotFoundException("Game not found with id: " + request.getGameId()));

        Advice advice = new Advice();
        advice.setNote(request.getNote());
        advice.setComment(request.getComment());
        advice.setCreatedDate(LocalDate.now());
        advice.setUser(user);
        advice.setGame(game);

        return adviceRepository.save(advice);
    }

    @Override
    public Boolean deleteAdvice(Long adviceId, UserDetails userDetails) {
        Advice advice = adviceRepository.findById(adviceId)
                .orElseThrow(() -> new NotFoundException("Advice not found with id: " + adviceId));

        User currentUser = getUserFromUserDetails(userDetails);

        if (!advice.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this advice");
        }

        adviceRepository.delete(advice);
        return true;
    }

    @Override
    // WARN: this function is not protected and should be used only by an admin
    public Boolean deleteAdviceAdmin(Long adviceId) {
        Advice advice = adviceRepository.findById(adviceId)
                .orElseThrow(() -> new NotFoundException("Advice not found with id: " + adviceId));

        adviceRepository.delete(advice);
        return true;
    }

    @Override
    public Advice updateAdvice(UpdateAdviceRequest request, UserDetails userDetails) {
        Advice advice = adviceRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Advice not found with id: " + request.getId()));

        User currentUser = getUserFromUserDetails(userDetails);

        if (!advice.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to update this advice");
        }

        advice.setNote(request.getNote());
        advice.setComment(request.getComment());

        return adviceRepository.save(advice);
    }

    @Override
    public List<Advice> getAdviceByGameId(Long gameId) {
        return adviceRepository.findByGameId(gameId);
    }

    private User getUserFromUserDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }
}
