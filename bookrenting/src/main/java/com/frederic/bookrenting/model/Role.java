package com.frederic.bookrenting.model;

public enum Role {
    ADMIN,
    STAFF,
    CUSTOMER;

    public static Role fromString(String roleStr) {
        if (roleStr == null)
            return CUSTOMER;
        try {
            return Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return CUSTOMER;
        }
    }
}
