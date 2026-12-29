package com.zylos.backend.features.user;

import com.zylos.backend.features.user.dto.NewUser;
import com.zylos.backend.features.user.dto.UserCredentials;
import com.zylos.backend.features.user.dto.UserPrivateResponse;
import com.zylos.backend.features.user.dto.UserPublicResponse;
import com.zylos.backend.features.user.entity.User;
import com.zylos.backend.features.user.exception.UserAlreadyExistsException;
import com.zylos.backend.features.user.exception.UserNotFoundException;
import jakarta.transaction.Transactional;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String REGISTRATION_CONFLICT_MESSAGE =
            "Registration failed due to conflicting user data.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(NewUser newUser) {
        Map<String, String> errors = new HashMap<>();
        if (userRepository.existsByEmail(newUser.email())) {
            errors.put("email", "Email is already in use.");
        }
        if (userRepository.existsByUsername(newUser.username())) {
            errors.put("username", "Username is already in use.");
        }
        if (!errors.isEmpty()) {
            throw new UserAlreadyExistsException(errors, REGISTRATION_CONFLICT_MESSAGE);
        }

        User user = User.create(
                newUser.firstName(),
                newUser.lastName(),
                newUser.email(),
                newUser.username(),
                passwordEncoder.encode(newUser.rawPassword()),
                newUser.role()
        );

        // Race: between check & save another request can save the entry
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException(Map.of(), REGISTRATION_CONFLICT_MESSAGE);
        }
    }

    public Optional<UserCredentials> findCredentials(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .map(user -> new UserCredentials(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getPassword(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getAvatarUrl(),
                        user.getRole(),
                        user.getStatus()
                ));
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
