package com.kanak.TaskManager.models;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.*;
import java.util.stream.Collectors;

public class AuthUserDetails implements OAuth2User, UserDetails {
    private Long id;
    private final String email;  // Changed from username to email
    private final String password;
    private boolean active;
    private final List<GrantedAuthority> authority;
    private Map<String, Object> attributes;

    public AuthUserDetails(AppUser appUser){
        this.id = appUser.getId();
        this.email = appUser.getEmail();  // Changed from getUsername() to getEmail()
        this.password = appUser.getPassword();
        this.active = appUser.isActive();
        this.authority = Arrays
                .stream(appUser.getRole().split(","))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    public AuthUserDetails(long id, String email, String password, List<GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;  // Changed from username to email
        this.password = password;
        this.authority = authorities;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authority;
    }

    @Override
    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getUsername() {
        // Spring Security expects getUsername(), but we return email
        return email;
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
        return active;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public static AuthUserDetails create(AppUser appUser) {
        List<GrantedAuthority> authorities = Collections.
                singletonList(new SimpleGrantedAuthority("ROLE_USER"));

        return new AuthUserDetails(
                appUser.getId(),
                appUser.getEmail(),  // Changed from getUsername() to getEmail()
                appUser.getPassword(),
                authorities
        );
    }

    public static AuthUserDetails create(AppUser appUser, Map<String, Object> attributes) {
        AuthUserDetails userPrincipal = AuthUserDetails.create(appUser);
        userPrincipal.setAttributes(attributes);
        return userPrincipal;
    }

    @Override
    public String getName() {
        return null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
