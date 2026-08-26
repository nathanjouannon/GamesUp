package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.entities.Wishlist;
import org.springframework.security.core.userdetails.UserDetails;

public interface IWishListService {
    Boolean addWishGame(Long gameId, UserDetails userDetails);
    Wishlist getAll(UserDetails userDetails);
    Boolean deleteWish(Long gameId, UserDetails userDetails);
}
