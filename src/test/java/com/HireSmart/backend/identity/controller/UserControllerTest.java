package com.HireSmart.backend.identity.controller;

import com.HireSmart.backend.identity.dto.UserResponse;
import com.HireSmart.backend.identity.enums.Role;
import com.HireSmart.backend.identity.enums.UserStatus;
import com.HireSmart.backend.identity.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private UserController userController;

    @Test
    void me_returnsCurrentUser() {
        when(jwt.getSubject()).thenReturn("42");

        UserResponse expected = new UserResponse(
                42L,
                "user@hiresmart.com",
                Role.RECRUITER,
                UserStatus.ACTIVE,
                Instant.now()
        );
        when(userService.getCurrentUser(42L)).thenReturn(expected);

        UserResponse response = userController.me(jwt);

        assertNotNull(response);
        assertEquals(42L, response.id());
        assertEquals("user@hiresmart.com", response.email());
    }
}
