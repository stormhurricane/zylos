package com.zylos.backend.auth;

import com.zylos.backend.auth.dto.AuthResult;
import com.zylos.backend.auth.dto.LoginRequest;
import com.zylos.backend.auth.dto.RegisterRequest;
import com.zylos.backend.core.security.CustomUserDetails;
import com.zylos.backend.core.security.JwtUtils;
import com.zylos.backend.features.user.UserService;
import com.zylos.backend.features.user.dto.UserPrivateResponse;
import com.zylos.backend.features.user.entity.User;
import com.zylos.backend.features.user.exception.UserAlreadyExistsException;
import jakarta.transaction.Transactional;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor  
public class AuthService {

    private static final String REGISTRATION_CONFLICT_MESSAGE =
            "Registration failed due to conflicting user data.";

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional 
    public void register(RegisterRequest request) {
        Map<String, String> errors = new HashMap<>();
        if (userService.emailExists(request.email())) {
            errors.put("email", "Email is already in use.");
        }
        if (userService.usernameExists(request.username())) {
            errors.put("username", "Username is already in use.");
        }
        if (!errors.isEmpty()) {
            throw new UserAlreadyExistsException(errors, REGISTRATION_CONFLICT_MESSAGE);
        }

        User user = User.create(
                request.firstName(), 
                request.lastName(), 
                request.email(), 
                request.username(), 
                passwordEncoder.encode(request.password()), 
                request.role()
        );

        // Race: between check & save another request can save the entry
        try {
            userService.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException(Map.of(), REGISTRATION_CONFLICT_MESSAGE);
        }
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
