package com.zylos.backend.features.user;

import com.zylos.backend.features.user.dto.UserPrivateResponse;
import com.zylos.backend.features.user.dto.UserPublicResponse;
import com.zylos.backend.features.user.entity.User;
import com.zylos.backend.features.user.exception.UserNotFoundException;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor  
public class UserService {
    
    private final UserRepository userRepository;

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public User save(User user) {
        return userRepository.saveAndFlush(user);
    }

    public UserPrivateResponse getPrivateProfile(UUID userId) {
        return toPrivateResponse(findOrThrow(userId));
    }

    public UserPrivateResponse toPrivateResponse(User user) {
        return new UserPrivateResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getUsername(),
            user.getEmail(),
            user.getAvatarUrl(),
            Set.of(user.getRole().name())
        );
    }

    public UserPublicResponse getPublicProfile(UUID userId) {
        User user = findOrThrow(userId);
        return new UserPublicResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getUsername(),
            user.getAvatarUrl()
        );
    }

    private User findOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
    }

}
