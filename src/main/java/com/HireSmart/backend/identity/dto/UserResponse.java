package com.HireSmart.backend.identity.dto;

import com.HireSmart.backend.identity.entity.AppUser;
import com.HireSmart.backend.identity.enums.Role;
import com.HireSmart.backend.identity.enums.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        Role role,
        UserStatus status,
        Instant createdAt
) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
