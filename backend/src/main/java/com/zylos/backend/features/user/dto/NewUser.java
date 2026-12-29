package com.zylos.backend.features.user.dto;

import com.zylos.backend.features.user.SystemRole;

public record NewUser(
        String firstName,
        String lastName,
        String email,
        String username,
        String rawPassword,
        SystemRole role
) {}
