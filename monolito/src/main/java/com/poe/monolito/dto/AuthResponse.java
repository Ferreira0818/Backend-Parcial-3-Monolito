package com.poe.monolito.dto;

import com.poe.monolito.entity.enums.Role;

public record AuthResponse(
    Long id,
    String name,
    String email,
    Role role,
    String token
) {
    public AuthResponse(Long id, String name, String email, Role role) {
        this(id, name, email, role, null);
    }
}