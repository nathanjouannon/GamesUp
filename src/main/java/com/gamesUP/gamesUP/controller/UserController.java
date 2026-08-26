package com.gamesUP.gamesUP.controller;

import com.gamesUP.gamesUP.Dto.Request.UpdateAccountRequest;
import com.gamesUP.gamesUP.Dto.Response.UserDto;
import com.gamesUP.gamesUP.Service.IUserService;
import com.gamesUP.gamesUP.entities.Role;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private IUserService userService;

    @PatchMapping("/role/{role}/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Boolean updateUserRole(@PathVariable Role role, @PathVariable Long userId) {
        return userService.updateUserRole(role, userId);
    }

    @PatchMapping
    @PreAuthorize("hasRole('CLIENT')")
    public UserDto updateAccount(@Valid @RequestBody UpdateAccountRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        return userService.updateAccount(request, userDetails);
    }

    @DeleteMapping
    @PreAuthorize("hasRole('CLIENT')")
    public Boolean deleteAccount(@AuthenticationPrincipal UserDetails userDetails) {
        return userService.deleteAccount(userDetails);
    }

    // plan a way to update password
    // -> Endpoint that sent a link
    // endpoint to update in database
}


