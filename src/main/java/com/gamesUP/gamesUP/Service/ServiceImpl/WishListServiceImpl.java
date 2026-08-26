package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Repository.GameRepository;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Repository.WishListRepository;
import com.gamesUP.gamesUP.Service.IWishListService;
import com.gamesUP.gamesUP.entities.Game;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.entities.Wishlist;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class WishListServiceImpl implements IWishListService {
    private final WishListRepository wishlistRepository;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;

    public WishListServiceImpl(WishListRepository wishlistRepository, GameRepository gameRepository, UserRepository userRepository) {
        this.wishlistRepository = wishlistRepository;
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Boolean addWishGame(Long gameId, UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game not found with id: " + gameId));

        Wishlist wishlist = user.getWishList();

        // Création automatique de la wishlist si l'utilisateur n'en a pas encore
        if (wishlist == null) {
            wishlist = new Wishlist();
            wishlist.setWishes(new ArrayList<>());
            wishlist.setCreatedDate(LocalDate.now());
            wishlist.setUpdatedDate(LocalDate.now());
            wishlist.setUser(user);

            wishlist = wishlistRepository.save(wishlist);

            user.setWishList(wishlist);
            userRepository.save(user);
        }

        if (wishlist.getWishes() == null) {
            wishlist.setWishes(new ArrayList<>());
        }

        boolean alreadyInWishlist = wishlist.getWishes().stream()
                .anyMatch(g -> g.getId().equals(gameId));

        if (!alreadyInWishlist) {
            wishlist.getWishes().add(game);
            wishlist.setUpdatedDate(LocalDate.now());
            wishlistRepository.save(wishlist);
        }

        return true;
    }

    @Override
    public Wishlist getAll(UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        Wishlist wishlist = user.getWishList();

        if (wishlist == null) {
            throw new NotFoundException("No wishlist found for this user");
        }

        return wishlist;
    }

    @Override
    public Boolean deleteWish(Long gameId, UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        Wishlist wishlist = user.getWishList();

        if (wishlist == null) {
            throw new NotFoundException("No wishlist found for this user");
        }

        boolean removed = wishlist.getWishes().removeIf(g -> g.getId().equals(gameId));

        if (!removed) {
            throw new NotFoundException("Game with id " + gameId + " is not in the wishlist");
        }

        wishlist.setUpdatedDate(LocalDate.now());
        wishlistRepository.save(wishlist);

        return true;
    }

    private User getUserFromUserDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }
}
