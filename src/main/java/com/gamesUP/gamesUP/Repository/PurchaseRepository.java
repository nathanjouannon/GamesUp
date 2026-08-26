package com.gamesUP.gamesUP.Repository;

import com.gamesUP.gamesUP.entities.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    Optional<List<Purchase>> findByUserId(Long userId);
}
