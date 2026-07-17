package com.carrental.auth.entity;

public enum UserRole {
    TENANT_ADMIN(1),
    STAFF(2),
    SALE(3);

    private final int value;

    UserRole(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static UserRole fromValue(int value) {
        for (UserRole role : UserRole.values()) {
            if (role.value == value) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown user role value: " + value);
    }
}
