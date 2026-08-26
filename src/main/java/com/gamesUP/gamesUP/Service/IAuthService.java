package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Dto.Request.LoginRequest;
import com.gamesUP.gamesUP.Dto.Request.RegisterRequest;
import com.gamesUP.gamesUP.Dto.Response.AuthResponse;
import com.gamesUP.gamesUP.Dto.Response.UserDto;

public interface IAuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
