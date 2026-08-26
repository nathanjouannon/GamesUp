package com.gamesUP.gamesUP.Repository;

import com.gamesUP.gamesUP.entities.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishListRepository extends JpaRepository<Wishlist, Long> {
}
