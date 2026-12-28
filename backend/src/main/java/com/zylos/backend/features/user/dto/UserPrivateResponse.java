package com.zylos.backend.features.user.dto;

import java.util.Set;
import java.util.UUID;

public record UserPrivateResponse(
        UUID id,
        String firstName,
        String lastName,
        String username,
        String email,
        String avatarUrl,
        Set<String> roles
) {}
