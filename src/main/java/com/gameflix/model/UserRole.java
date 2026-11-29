package com.gameflix.model;

public enum UserRole {
    ADMIN("Admin"),
    USER("User");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}