package com.zylos.backend.auth.dto;

import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        String avaterUrl,
        Set<String> roles
) {}
