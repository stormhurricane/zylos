package com.zylos.backend.auth;

import com.zylos.backend.auth.dto.AuthResult;
import com.zylos.backend.auth.dto.LoginRequest;
import com.zylos.backend.auth.dto.RegisterRequest;
import com.zylos.backend.core.security.CustomUserDetails;
import com.zylos.backend.core.security.JwtUtils;
import com.zylos.backend.features.user.UserService;
import com.zylos.backend.features.user.dto.NewUser;
import com.zylos.backend.features.user.dto.UserPrivateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public void register(RegisterRequest request) {
        userService.register(new NewUser(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.username(),
                request.password(),
                request.role().toSystemRole()
        ));
    }

    public AuthResult login(LoginRequest loginData) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginData.identifier(),
                loginData.password()
            )
        );

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();

        ResponseCookie cookie = jwtUtils.generateJwtCookie(userDetails);
        UserPrivateResponse user = new UserPrivateResponse(
                userDetails.getId(),
                userDetails.getFirstName(),
                userDetails.getLastName(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                userDetails.getAvatarUrl(),
                userDetails.getRoles()
        );
        return new AuthResult(cookie, user);
    }

    public ResponseCookie logout() {
        return jwtUtils.getCleanJwtCookie();
    }

}
