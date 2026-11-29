package com.gameflix.dto.user;

import com.gameflix.model.UserRole;

public record CreateUserCommand(
        String email,
        String passwordHash,
        String name,
        UserRole role
) {}