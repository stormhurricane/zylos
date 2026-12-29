package com.zylos.backend.core.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zylos.backend.features.user.SystemRole;
import com.zylos.backend.features.user.UserStatus;
import com.zylos.backend.features.user.dto.UserCredentials;
import jakarta.servlet.http.Cookie;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletRequest;

public class JwtUtilsTest {

    private JwtUtils jwtUtils;
    private final String jwtSecret 
            = "einSehrLangerUndSichererGeheimerSchluesselMitMindestens32Zeichen";
    private final long jwtExpirationMs = 3600000;
    private final String jwtTokenName = "jwt";

    @BeforeEach 
    public void setup() {
        this.jwtUtils = new JwtUtils(jwtSecret, jwtExpirationMs, jwtTokenName, false);  
    }

    private UserCredentials createUser() {
        return new UserCredentials(
                null,
                "johndoe",
                "john.doe@example.com",
                "password",
                "John",
                "Doe",
                null,
                SystemRole.TEACHER,
                UserStatus.APPROVED
        );
    }

    @Test 
    public void shouldGenerateAndValidateTokenSuccesfully() {
        UserCredentials user = createUser();
        
        CustomUserDetails userDetails = new CustomUserDetails(user);

        ResponseCookie cookie = jwtUtils.generateJwtCookie(userDetails);
        String token = cookie.getValue();

        assertNotNull(token);
        assertNotEquals(token, "");

        assertEquals(Optional.of("johndoe"), jwtUtils.extractUsername(token));
        // If we need more from the token, add more assertions
    }

    @Test
    public void shouldReturnFalse_whenTokenIsInvalid() {
        String invalidToken = "invalid.jwt.token";
        assertTrue(jwtUtils.extractUsername(invalidToken).isEmpty());
    }

    @Test 
    public void shouldReturnFalse_whenTokenIsManipulated() {
        UserCredentials user = createUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        ResponseCookie cookie = jwtUtils.generateJwtCookie(userDetails);
        String token = cookie.getValue();

        String[] tokenParts = token.split("\\.");
        tokenParts[1] += "invalid";
        token = String.join(".", tokenParts);
        
        assertTrue(jwtUtils.extractUsername(token).isEmpty());
    }

    @Test
    public void shouldReturnFalsed_whenTokenIsGeneratedWithAnotherSecret() {
        JwtUtils differenJwtUtils = new JwtUtils(
                "einAndererSehrLangerUndSichererGeheimerSchluesselMitMindestens32Zeichen", 
                jwtExpirationMs, 
                jwtTokenName,
                false
        );
        UserCredentials user = createUser();

        CustomUserDetails userDetails = new CustomUserDetails(user);

        ResponseCookie cookie = differenJwtUtils.generateJwtCookie(userDetails);
        String token = cookie.getValue();

        assertTrue(jwtUtils.extractUsername(token).isEmpty());
    }

    @Test
    public void shouldReturnFalse_whenTokenIsExpired() throws InterruptedException {
        JwtUtils localJwtUtils = new JwtUtils(jwtSecret, 1, jwtTokenName, false);

        UserCredentials user = createUser();

        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        ResponseCookie cookie = localJwtUtils.generateJwtCookie(customUserDetails);
        String token = cookie.getValue();

        Thread.sleep(10);

        assertTrue(localJwtUtils.extractUsername(token).isEmpty());
    }

    @Test
    public void shouldExtractJwtFromCookie_whenCookieIsPresent() {
        Cookie[] cookies = {new Cookie("jwt", "sample-jwt-token-value")};

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(cookies);

        String token = jwtUtils.getJwtFromCookie(request);
        assertEquals("sample-jwt-token-value", token);
    }
    
    
    @Test 
    public void shouldReturnNullFromCookie_whenCookieIsMissingOrHasWrongName() {
        MockHttpServletRequest requestWithOutCookies = new MockHttpServletRequest();
        MockHttpServletRequest requestWithWrongCookie = new MockHttpServletRequest();

        Cookie[] cookies = {new Cookie("other_cookie", "other-string")};
        requestWithWrongCookie.setCookies(cookies);

        String tokenA = jwtUtils.getJwtFromCookie(requestWithOutCookies);
        String tokenB = jwtUtils.getJwtFromCookie(requestWithWrongCookie);

        assertNull(tokenA);
        assertNull(tokenB);
    }

    @Test 
    public void shouldGenerateCleanJwtCookieForLogout() {
        ResponseCookie cleanCookie = jwtUtils.getCleanJwtCookie();

        assertEquals("jwt", cleanCookie.getName());
        assertEquals("", cleanCookie.getValue());
        assertEquals(0, cleanCookie.getMaxAge().getSeconds());
        assertEquals("/", cleanCookie.getPath());
        assertTrue(cleanCookie.isHttpOnly());
    }

    @Test 
    public void cookieSecurityFlags() {
        UserCredentials user = createUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        ResponseCookie cookie = jwtUtils.generateJwtCookie(userDetails);
        
        assertTrue(cookie.isHttpOnly());
        assertFalse(cookie.isSecure()); // Local is not secure
        assertEquals("lax", cookie.getSameSite()); // or "Lax" depending on your configuration
    }
}
