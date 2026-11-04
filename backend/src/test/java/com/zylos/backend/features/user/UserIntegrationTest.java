package com.zylos.backend.features.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.BaseIntegrationTest;
import com.zylos.backend.TestUserHelper;
import com.zylos.backend.core.exception.ErrorResponse;
import com.zylos.backend.features.user.dto.UserPrivateResponse;
import com.zylos.backend.features.user.dto.UserPublicResponse;
import com.zylos.backend.features.user.entity.User;
import jakarta.servlet.http.Cookie;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc 
public class UserIntegrationTest extends BaseIntegrationTest {

    @Autowired 
    private MockMvc mockMvc;
    @Autowired 
    private UserRepository userRepository;
    @Autowired 
    private PasswordEncoder passwordEncoder;

    @BeforeEach 
    public void setup() {
        userRepository.deleteAll();
    }

    @Test 
    public void getPrivateProfileSuccessfully() throws Exception {
        User user = TestUserHelper.createAndSaveUserToDb(passwordEncoder, userRepository);
        Cookie cookie = TestUserHelper.getJwtCookieForUser(mockMvc);

        String responseJson = mockMvc.perform(
                get("/api/v1/users/me")
                .cookie(cookie)
        )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserPrivateResponse userResponse = objectMapper.readValue(
                responseJson, 
                UserPrivateResponse.class
        );
        
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(userResponse.id()).isEqualTo(user.getId());
            softly.assertThat(userResponse.email()).isEqualTo(user.getEmail());
            softly.assertThat(userResponse.username()).isEqualTo(user.getUsername());
            softly.assertThat(userResponse.firstName()).isEqualTo(user.getFirstName());
            softly.assertThat(userResponse.lastName()).isEqualTo(user.getLastName());
        });
    }

    @Test
    public void getPrivateProfileWithoutAuthentication_shouldReturnUnauthorized() throws Exception {
        String response = mockMvc.perform(
                get("/api/v1/users/me")
        )
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse errorResponse = objectMapper.readValue(response, ErrorResponse.class);
        assertThat(errorResponse.message()).isEqualTo("Invalid Login data or expired token");
    }

    @Test 
    public void getPublicProfileSuccessfully() throws Exception {
        User user = TestUserHelper.createAndSaveUserToDb(passwordEncoder, userRepository);
        Cookie cookie = TestUserHelper.getJwtCookieForUser(mockMvc);

        String responseJson = mockMvc.perform(
                get("/api/v1/users/" + user.getId())
                .cookie(cookie)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();
        
        assertThat(responseJson).doesNotContain("email");

        UserPublicResponse userResponse = objectMapper.readValue(
                responseJson,
                UserPublicResponse.class
        );

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(userResponse.id()).isEqualTo(user.getId());
            softly.assertThat(userResponse.username()).isEqualTo(user.getUsername());
            softly.assertThat(userResponse.firstName()).isEqualTo(user.getFirstName());
            softly.assertThat(userResponse.lastName()).isEqualTo(user.getLastName());
        });
    }

    @Test 
    public void getPublicProfileWithIncorrectId_shouldReturnNotFound() throws Exception {
        TestUserHelper.createAndSaveUserToDb(passwordEncoder, userRepository);
        Cookie cookie = TestUserHelper.getJwtCookieForUser(mockMvc);

        String responseJson = mockMvc.perform(
                get("/api/v1/users/00000000-0000-0000-0000-000000000000")
                .cookie(cookie)
        )
                .andExpect(status().isNotFound())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ErrorResponse errorResponse = objectMapper.readValue(responseJson, ErrorResponse.class);

        assertThat(errorResponse.message())
                .isEqualTo("User not found with id: 00000000-0000-0000-0000-000000000000");
    }
    
}
