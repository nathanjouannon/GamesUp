package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.CreateAdviceRequest;
import com.gamesUP.gamesUP.Dto.Request.UpdateAdviceRequest;
import com.gamesUP.gamesUP.entities.Advice;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface IAdviceService {
    Advice addAdvice(CreateAdviceRequest request, UserDetails userDetails);
    Boolean deleteAdvice(Long adviceId, UserDetails userDetails);
    Boolean deleteAdviceAdmin(Long adviceId);
    Advice updateAdvice(UpdateAdviceRequest request, UserDetails userDetails);
    List<Advice> getAdviceByGameId(Long gameId);
}
