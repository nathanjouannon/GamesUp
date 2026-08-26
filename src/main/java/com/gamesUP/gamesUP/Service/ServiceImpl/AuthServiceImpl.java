package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.LoginRequest;
import com.gamesUP.gamesUP.Dto.Request.RegisterRequest;
import com.gamesUP.gamesUP.Dto.Response.AuthResponse;
import com.gamesUP.gamesUP.Dto.Response.UserDto;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.IAuthService;
import com.gamesUP.gamesUP.entities.Role;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.BadRequestException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already in use");
        }

        User user = new User();
        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CLIENT);
        user.setCreatedDate(LocalDate.now());
        user.setUpdatedDate(LocalDate.now());

        userRepository.save(user);

        UserDetails userDetails = toUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setToken(token);

        UserDto userDto = new UserDto();
        userDto.setFirstname(request.getFirstname());
        userDto.setLastname(request.getLastname());
        userDto.setEmail(request.getEmail());
        userDto.setCreatedDate(LocalDate.now());
        userDto.setUpdatedDate(LocalDate.now());

        authResponse.setUser(userDto);
        return authResponse;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserDetails userDetails = toUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setToken(token);

        UserDto userDto = new UserDto();
        userDto.setFirstname(user.getFirstname());
        userDto.setLastname(user.getLastname());
        userDto.setEmail(user.getEmail());
        userDto.setCreatedDate(user.getCreatedDate());
        userDto.setUpdatedDate(user.getUpdatedDate());

        authResponse.setUser(userDto);
        return authResponse;
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .build();
    }
}
