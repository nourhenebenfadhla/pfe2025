package com.example.pfe2.service;

import com.example.pfe2.entity.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

public class CustomUserDetails implements UserDetails {
    private String username;
    private String email;
    private String password;
    private Set<Role> roles;  // Attribut pour les rôles
    private Collection<? extends GrantedAuthority> authorities;

    // Constructeur
    public CustomUserDetails(String username, String email, String password, Set<Role> roles, Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.roles = roles;
        this.authorities = authorities;
    }

    // Implémentation des méthodes de UserDetails

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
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
        return true;
    }

    // Getter pour l'email
    public String getEmail() {
        return email;
    }

    // Getter pour les rôles
    public Set<Role> getRoles() {
        return roles;  // Accéder aux rôles de l'utilisateur
    }
}
