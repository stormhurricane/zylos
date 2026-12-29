package com.zylos.backend.auth;

import com.zylos.backend.auth.dto.AuthResult;
import com.zylos.backend.auth.dto.LoginRequest;
import com.zylos.backend.auth.dto.RegisterRequest;
import com.zylos.backend.features.user.dto.UserPrivateResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor 
@Slf4j 
@RestController 
@RequestMapping ("api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping ("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        log.debug("Registering user: {}", request.username());
        authService.register(request);
        return ResponseEntity.noContent().build(); // 204 instead of 201, because no URI returns
    }

    @PostMapping ("/login")
    public ResponseEntity<UserPrivateResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResult authResult = authService.login(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authResult.cookie().toString())
                .body(authResult.user());
    }

    @PostMapping ("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie cleanCookie = authService.logout();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanCookie.toString())
                .build();
    }
}
