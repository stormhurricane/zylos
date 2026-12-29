package com.zylos.backend.features.user.dto;

import com.zylos.backend.features.user.SystemRole;
import com.zylos.backend.features.user.UserStatus;
import java.util.UUID;

/**
 * Immutable snapshot of a user's authentication-relevant data.
 * Decouples the security layer from the JPA entity.
 */
public record UserCredentials(
        UUID id,
        String username,
        String email,
        String password,
        String firstName,
        String lastName,
        String avatarUrl,
        SystemRole role,
        UserStatus status
) {}
