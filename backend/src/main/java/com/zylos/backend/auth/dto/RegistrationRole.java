package com.zylos.backend.auth.dto;

import com.zylos.backend.features.user.SystemRole;

public enum RegistrationRole {
    STUDENT,
    TEACHER;

    public SystemRole toSystemRole() {
        return SystemRole.valueOf(name());
    }
}
