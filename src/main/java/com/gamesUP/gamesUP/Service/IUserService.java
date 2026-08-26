package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.UpdateAccountRequest;
import com.gamesUP.gamesUP.Dto.Response.UserDto;
import com.gamesUP.gamesUP.entities.Role;
import org.springframework.security.core.userdetails.UserDetails;

public interface IUserService {
    Boolean updateUserRole(Role role, Long userId);
    UserDto updateAccount(UpdateAccountRequest request, UserDetails userDetails);
    Boolean deleteAccount(UserDetails userDetails);
}
