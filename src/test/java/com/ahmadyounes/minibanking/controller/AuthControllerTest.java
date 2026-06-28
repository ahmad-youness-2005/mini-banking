package com.ahmadyounes.minibanking.controller;

import com.ahmadyounes.minibanking.dto.AuthResponse;
import com.ahmadyounes.minibanking.dto.RegisterRequest;
import com.ahmadyounes.minibanking.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private com.ahmadyounes.minibanking.security.JwtAuthFilter jwtAuthFilter;

    @MockBean
    private com.ahmadyounes.minibanking.security.CustomUserDetailsService customUserDetailsService;

    @Test
    void register_returnsCreatedWithToken() throws Exception {
        RegisterRequest request = new RegisterRequest("john", "john@example.com", "password123");
        when(authService.register(any())).thenReturn(AuthResponse.of("jwt-token", "john"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.username").value("john"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }
}
