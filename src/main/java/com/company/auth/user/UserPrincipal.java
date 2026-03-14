package com.company.auth.user;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

public record UserPrincipal(Long userId,
                            String username,
                            String password,
                            boolean enabled,
                            Collection<? extends GrantedAuthority> authorities) implements UserDetails {

    public static UserPrincipal fromEntity(UserAccountEntity entity) {
        return new UserPrincipal(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.isEnabled(),
                entity.getRoles().stream().map(RoleEntity::getName).map(SimpleGrantedAuthority::new).collect(Collectors.toSet())
        );
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
