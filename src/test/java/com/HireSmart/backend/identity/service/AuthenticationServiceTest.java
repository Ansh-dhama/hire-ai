package com.HireSmart.backend.identity.service;

import com.HireSmart.backend.identity.dto.LoginRequest;
import com.HireSmart.backend.identity.dto.LoginResponse;
import com.HireSmart.backend.identity.dto.RegisterRequest;
import com.HireSmart.backend.identity.dto.UserResponse;
import com.HireSmart.backend.identity.entity.AppUser;
import com.HireSmart.backend.identity.enums.Role;
import com.HireSmart.backend.identity.enums.UserStatus;
import com.HireSmart.backend.identity.exception.UserAlreadyExistsException;
import com.HireSmart.backend.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthenticationService authService;

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest("test@hiresmart.com", "Secret123!");
        when(userRepository.existsByEmail("test@hiresmart.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123!")).thenReturn("hashedPassword");

        AppUser savedUser = new AppUser();
        savedUser.setId(1L);
        savedUser.setEmail("test@hiresmart.com");
        savedUser.setPasswordHash("hashedPassword");
        savedUser.setRole(Role.CANDIDATE);
        savedUser.setStatus(UserStatus.ACTIVE);
        savedUser.setCreatedAt(Instant.now());

        when(userRepository.save(any(AppUser.class))).thenReturn(savedUser);

        UserResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("test@hiresmart.com", response.email());
        assertEquals(Role.CANDIDATE, response.role());
    }

    @Test
    void register_userAlreadyExistsThrows() {
        RegisterRequest request = new RegisterRequest("test@hiresmart.com", "Secret123!");
        when(userRepository.existsByEmail("test@hiresmart.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest("test@hiresmart.com", "Secret123!");

        AppUser user = new AppUser();
        user.setId(1L);
        user.setEmail("test@hiresmart.com");
        user.setPasswordHash("hashedPassword");
        user.setRole(Role.RECRUITER);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(Instant.now());

        when(userRepository.findByEmail("test@hiresmart.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret123!", "hashedPassword")).thenReturn(true);
        when(tokenService.generateAccessToken(user)).thenReturn("mock.jwt.token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertEquals(1L, response.user().id());
    }

    @Test
    void login_badCredentialsThrows() {
        LoginRequest request = new LoginRequest("test@hiresmart.com", "WrongPassword");

        AppUser user = new AppUser();
        user.setEmail("test@hiresmart.com");
        user.setPasswordHash("hashedPassword");
        user.setStatus(UserStatus.ACTIVE);

        when(userRepository.findByEmail("test@hiresmart.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword", "hashedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }

    @Test
    void login_disabledAccountThrows() {
        LoginRequest request = new LoginRequest("test@hiresmart.com", "Secret123!");

        AppUser user = new AppUser();
        user.setEmail("test@hiresmart.com");
        user.setStatus(UserStatus.DISABLED);

        when(userRepository.findByEmail("test@hiresmart.com")).thenReturn(Optional.of(user));

        assertThrows(DisabledException.class, () -> authService.login(request));
    }
}
