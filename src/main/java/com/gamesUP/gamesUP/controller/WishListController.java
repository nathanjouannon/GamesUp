package com.gamesUP.gamesUP.controller;

import com.gamesUP.gamesUP.Service.IWishListService;
import com.gamesUP.gamesUP.entities.Wishlist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wish")
public class WishListController {

    @Autowired
    private IWishListService wishListService;

    @PostMapping("/{gameId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Boolean> addWishGame(@PathVariable Long gameId, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(wishListService.addWishGame(gameId, userDetails));
    }

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Wishlist> getWishList(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(wishListService.getAll(userDetails));
    }

    @DeleteMapping("/{gameId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Boolean> deleteWish(@PathVariable Long gameId, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(wishListService.deleteWish(gameId, userDetails));
    }
}
