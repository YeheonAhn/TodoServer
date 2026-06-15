package com.example.todoserver.service;

import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.auth.AuthLoginRequest;
import com.example.todoserver.dto.auth.AuthSignUpRequest;
import com.example.todoserver.dto.auth.AuthTokenResponse;
import com.example.todoserver.dto.auth.AuthUserResponse;
import com.example.todoserver.exception.BusinessException;
import com.example.todoserver.exception.ErrorCode;
import com.example.todoserver.repository.UserRepository;
import com.example.todoserver.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.access-token-validity-ms}")
    private long accessTokenValidityMs;

    @Transactional
    public AuthUserResponse signUp(AuthSignUpRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role(UserRole.ROLE_USER)
                .build());
        return AuthUserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(AuthLoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        return new AuthTokenResponse(jwtTokenProvider.createToken(user), "Bearer", accessTokenValidityMs / 1000);
    }
}
