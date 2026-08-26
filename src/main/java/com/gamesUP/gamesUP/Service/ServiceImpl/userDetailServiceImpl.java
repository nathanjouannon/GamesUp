package com.gamesUP.gamesUP.Service.ServiceImpl;

import com.gamesUP.gamesUP.Repository.UserRepository;
import com.gamesUP.gamesUP.entities.User;
import com.gamesUP.gamesUP.exceptions.DeletedAccountException;
import com.gamesUP.gamesUP.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class userDetailServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws NotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));

        if (user.getDeleted()) throw new DeletedAccountException("Ce compte à été supprimé est n'est plus utilisable");

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                .build();
    }
}
