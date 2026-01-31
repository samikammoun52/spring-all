package com.school.payment.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class UserPrincipal {
    private final String username;
    private final Long studentId;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String username, Long studentId, Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.studentId = studentId;
        this.authorities = authorities;
    }

    public String getUsername() {
        return username;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public boolean hasRole(String role) {
        return authorities.stream()
                .anyMatch(a -> a.getAuthority().equals(role) || a.getAuthority().equals("ROLE_" + role));
    }
}
