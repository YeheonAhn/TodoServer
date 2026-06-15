package com.example.todoserver.controller;

import com.example.todoserver.dto.auth.AuthLoginRequest;
import com.example.todoserver.dto.auth.AuthSignUpRequest;
import com.example.todoserver.dto.auth.AuthTokenResponse;
import com.example.todoserver.dto.auth.AuthUserResponse;
import com.example.todoserver.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthUserResponse> signUp(@Valid @RequestBody AuthSignUpRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signUp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthTokenResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
