package com.HireSmart.backend.identity.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service("authorizationService")
public class AuthorizationService {

    public boolean isCurrentUser(Object requestedUserId, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject().equals(String.valueOf(requestedUserId));
        }
        return false;
    }
}
