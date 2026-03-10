package org.example.securitypractica.entity;

import org.springframework.security.core.GrantedAuthority;

public class Role implements GrantedAuthority {

    private final String name;

    public Role(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Role name cannot be null or empty");
        }
        this.name = name;
    }

    @Override
    public String getAuthority() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}