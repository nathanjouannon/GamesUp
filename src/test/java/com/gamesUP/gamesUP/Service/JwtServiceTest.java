package com.gamesUP.gamesUP.Service;

import com.gamesUP.gamesUP.Service.ServiceImpl.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void generateToken_thenExtractEmail_shouldReturnSameEmail() {
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("test@mail.com")
                .password("pwd")
                .authorities("ROLE_CLIENT")
                .build();

        String token = jwtService.generateToken(userDetails);
        String extractedEmail = jwtService.extractEmail(token);

        assertThat(extractedEmail).isEqualTo("test@mail.com");
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }
}
