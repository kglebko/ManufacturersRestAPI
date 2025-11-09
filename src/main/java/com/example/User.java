package com.example;

public class User extends Entity {
    private String login;
    private String passwordHash;
    private String role;
    private String fullName;

    public User() {}

    public User(String login, String passwordHash, String role, String fullName) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
    }

    public User(Long id, String login, String passwordHash, String role, String fullName) {
        super(id);
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
    }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    @Override
    public String toString() {
        return "User{id=" + getId() + ", login='" + login + "', role='" + role + "'}";
    }
}
