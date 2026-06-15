package com.example.todoserver.service;

import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.auth.AuthLoginRequest;
import com.example.todoserver.dto.auth.AuthSignUpRequest;
import com.example.todoserver.dto.auth.AuthTokenResponse;
import com.example.todoserver.dto.auth.AuthUserResponse;
import com.example.todoserver.exception.BusinessException;
import com.example.todoserver.repository.UserRepository;
import com.example.todoserver.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    JwtTokenProvider jwtTokenProvider;
    @InjectMocks
    AuthService authService;

    @Test
    void signUp_creates_user() {
        AuthSignUpRequest request = new AuthSignUpRequest("new@test.com", "password123", "newbie");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return User.builder()
                    .email(user.getEmail())
                    .password(user.getPassword())
                    .nickname(user.getNickname())
                    .role(UserRole.ROLE_USER)
                    .build();
        });

        AuthUserResponse response = authService.signUp(request);

        assertThat(response.email()).isEqualTo("new@test.com");
        assertThat(response.nickname()).isEqualTo("newbie");
    }

    @Test
    void login_returns_token() {
        AuthLoginRequest request = new AuthLoginRequest("user@test.com", "password123");
        User user = User.builder()
                .email("user@test.com")
                .password("encoded")
                .nickname("user")
                .role(UserRole.ROLE_USER)
                .build();
        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), "encoded")).thenReturn(true);
        when(jwtTokenProvider.createToken(user)).thenReturn("jwt-token");

        AuthTokenResponse response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void signUp_duplicate_email_throws() {
        AuthSignUpRequest request = new AuthSignUpRequest("dup@test.com", "password123", "dup");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.signUp(request))
                .isInstanceOf(BusinessException.class);
    }
}
