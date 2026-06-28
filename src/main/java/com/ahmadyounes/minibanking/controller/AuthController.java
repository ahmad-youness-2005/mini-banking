package com.ahmadyounes.minibanking.controller;

import com.ahmadyounes.minibanking.dto.AuthResponse;
import com.ahmadyounes.minibanking.dto.LoginRequest;
import com.ahmadyounes.minibanking.dto.RegisterRequest;
import com.ahmadyounes.minibanking.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
