package com.example.todoserver.controller;

import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.auth.AuthSignUpRequest;
import com.example.todoserver.dto.auth.AuthUserResponse;
import com.example.todoserver.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    AuthService authService;

    @Test
    void signup_returns_created() throws Exception {
        when(authService.signUp(any())).thenReturn(
                new AuthUserResponse(1L, "user@test.com", "user", UserRole.ROLE_USER)
        );

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthSignUpRequest("user@test.com", "password123", "user")
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("user@test.com"));
    }
}
