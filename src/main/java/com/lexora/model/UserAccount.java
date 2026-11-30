package com.lexora.model;

public record UserAccount(int id, String name, Role role) {
    public enum Role { LEARNER, INSTRUCTOR, ADMIN }
}
