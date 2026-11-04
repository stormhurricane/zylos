package com.zylos.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zylos.backend.features.user.SystemRole;
import com.zylos.backend.features.user.UserRepository;
import com.zylos.backend.features.user.entity.User;
import jakarta.servlet.http.Cookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

public class TestUserHelper {

    public static User createAndSaveUserToDb(PasswordEncoder passwordEncoder, 
            UserRepository userRepository) {
        User user = User.create(
                "John", 
                "Doe", 
                "john.doe@example.com", 
                "johndoe", 
                passwordEncoder.encode("password"), 
                SystemRole.STUDENT
        );
        userRepository.save(user);

        return user;
    }

    public static Cookie getJwtCookieForUser(MockMvc mockMvc)  throws Exception {
        String requestBody = """
            {
                "identifier": "johndoe",
                "password": "password"
            }
                """;

        MvcResult result = mockMvc.perform(
                post("/api/v1/auth/login")
                    .contentType("application/json")
                    .content(requestBody)   
        )
                .andExpect(status().isOk())
                .andReturn();

        // jwtCookie depends on cookie Naming
        return result.getResponse().getCookie("jwt");
    }
}
