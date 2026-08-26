package com.gamesUP.gamesUP.Repository;

import com.gamesUP.gamesUP.entities.Advice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdviceRepository extends JpaRepository<Advice, Long> {
    List<Advice> findByGameId(Long gameId);
    List<Advice> findByUserId(Long userId);
}
