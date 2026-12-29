package com.zylos.backend.core.security;

import com.zylos.backend.features.user.UserService;
import com.zylos.backend.features.user.dto.UserCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public CustomUserDetails loadUserByUsername(String username) {
        UserCredentials credentials = userService.findCredentials(username)
                .orElseThrow(() ->
                new UsernameNotFoundException("User not found with username: " + username)
        );

        return new CustomUserDetails(credentials);
    }

}
