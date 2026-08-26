package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Dto.Request.UpdateAccountRequest;
import com.gamesUP.gamesUP.Dto.Response.UserDto;
import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.Service.IUserService;
import com.gamesUP.gamesUP.entities.Role;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.BadRequestException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class UserServiceImpl implements IUserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Boolean updateUserRole(Role role, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));

        user.setRole(role);
        user.setUpdatedDate(LocalDate.now());
        userRepository.save(user);

        return true;
    }

    @Override
    public UserDto updateAccount(UpdateAccountRequest request, UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        // Vérifie que le nouvel email n'est pas déjà pris par un autre utilisateur
        if (!user.getEmail().equals(request.getEmail())) {
            userRepository.findByEmail(request.getEmail())
                    .ifPresent(existing -> {
                        throw new BadRequestException("Email already in use");
                    });
        }

        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setEmail(request.getEmail());
        user.setUpdatedDate(LocalDate.now());

        User saved = userRepository.save(user);

        return toDto(saved);
    }

    @Override
    public Boolean deleteAccount(UserDetails userDetails) {
        User user = getUserFromUserDetails(userDetails);

        user.setDeleted(true);
        user.setUpdatedDate(LocalDate.now());
        userRepository.save(user);

        return true;
    }

    private User getUserFromUserDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setFirstname(user.getFirstname());
        dto.setLastname(user.getLastname());
        dto.setEmail(user.getEmail());
        dto.setCreatedDate(user.getCreatedDate());
        dto.setUpdatedDate(user.getUpdatedDate());
        return dto;
    }
}
