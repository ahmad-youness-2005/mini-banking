package com.ahmadyounes.minibanking.service;

import com.ahmadyounes.minibanking.dto.AuthResponse;
import com.ahmadyounes.minibanking.dto.LoginRequest;
import com.ahmadyounes.minibanking.dto.RegisterRequest;
import com.ahmadyounes.minibanking.entity.Role;
import com.ahmadyounes.minibanking.entity.User;
import com.ahmadyounes.minibanking.exception.DuplicateUserException;
import com.ahmadyounes.minibanking.exception.UserNotFoundException;
import com.ahmadyounes.minibanking.repository.UserRepository;
import com.ahmadyounes.minibanking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_hashesPasswordAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("john", "john@example.com", "password123");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getUsername()).isEqualTo("john");
        assertThat(savedUser.getEmail()).isEqualTo("john@example.com");
        assertThat(savedUser.getPasswordHash()).isEqualTo("hashed-password");
        assertThat(savedUser.getRole()).isEqualTo(Role.USER);
        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("john");
    }

    @Test
    void register_rejectsDuplicateUsername() {
        RegisterRequest request = new RegisterRequest("john", "john@example.com", "password123");
        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessageContaining("already taken");
    }

    @Test
    void login_returnsTokenAfterAuthentication() {
        LoginRequest request = new LoginRequest("john", "password123");
        User user = User.builder()
                .username("john")
                .passwordHash("hashed-password")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("john", "password123")
        );
        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("john");
    }

    @Test
    void login_throwsWhenUserNotFoundAfterAuthentication() {
        LoginRequest request = new LoginRequest("john", "password123");

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("john");
    }
}
