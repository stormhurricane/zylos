package com.zylos.backend.auth.dto;

import com.zylos.backend.features.user.dto.UserPrivateResponse;
import org.springframework.http.ResponseCookie;

public record AuthResult(
        ResponseCookie cookie,
        UserPrivateResponse user
) {}
