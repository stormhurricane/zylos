package com.zylos.backend.core.security;

import com.zylos.backend.features.user.dto.UserCredentials;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter 
public class CustomUserDetails implements UserDetails {

    private final UUID id;
    private final String username;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String password;
    private final String avatarUrl;
    private final Set<String> roles;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(UserCredentials credentials) {
        this.id = credentials.id();
        this.username = credentials.username();
        this.email = credentials.email();
        this.password = credentials.password();
        this.avatarUrl = credentials.avatarUrl();
        this.firstName = credentials.firstName();
        this.lastName = credentials.lastName();

        this.roles = Set.of(credentials.role().name());

        this.authorities = Set.of(new SimpleGrantedAuthority("ROLE_" + credentials.role().name()));
    }

    @Override
    public boolean isAccountNonExpired() { 
        return true; 
    }

    @Override
    public boolean isAccountNonLocked() { 
        return true; 
    }

    @Override
    public boolean isCredentialsNonExpired() { 
        return true; 
    }

    @Override
    public boolean isEnabled() {
        // TODO: status not implemented yet. Take status from User and
        // return status == UserStatus.APPROVED; (login checks this automatically)
        return true;
    }
    
}
