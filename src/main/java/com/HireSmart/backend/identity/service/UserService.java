package com.HireSmart.backend.identity.service;

import com.HireSmart.backend.identity.dto.UserResponse;
import com.HireSmart.backend.identity.entity.AppUser;
import com.HireSmart.backend.identity.exception.UserNotFoundException;
import com.HireSmart.backend.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        return UserResponse.from(user);
    }
}
