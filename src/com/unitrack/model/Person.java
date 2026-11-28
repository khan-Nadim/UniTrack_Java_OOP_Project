package com.unitrack.model;

import java.util.Objects;

public abstract class Person {
    private String id;
    private String name;
    private String email;
    private String passwordSalt;
    private String passwordHash;

    protected Person(String id, String name, String email) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID is required");
        this.id = id.trim().toUpperCase();
        setName(name);
        setEmail(email);
    }
    public abstract String getRole();
    public String getId() { return id; }
    public void changeId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID is required");
        this.id = id.trim().toUpperCase();
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public boolean hasPassword() { return passwordSalt != null && passwordHash != null; }
    public String getPasswordSalt() { return passwordSalt == null ? "" : passwordSalt; }
    public String getPasswordHash() { return passwordHash == null ? "" : passwordHash; }
    public void setPassword(String password) {
        if (!PasswordSecurity.isValid(password))
            throw new IllegalArgumentException("Password must be at least 8 characters and include a letter and a number.");
        PasswordSecurity.Credential credential = PasswordSecurity.create(password);
        passwordSalt = credential.salt();
        passwordHash = credential.hash();
    }
    public boolean verifyPassword(String password) {
        return hasPassword() && PasswordSecurity.verify(password, passwordSalt, passwordHash);
    }
    public void restorePassword(String salt, String hash) {
        if (salt != null && !salt.isBlank() && hash != null && !hash.isBlank()) {
            passwordSalt = salt;
            passwordHash = hash;
        }
    }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        this.name = name.trim();
    }
    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$"))
            throw new IllegalArgumentException("Invalid email: " + email);
        this.email = email.trim();
    }
    @Override public boolean equals(Object o) {
        return o instanceof Person p && id.equals(p.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() {
        return String.format("%-8s %-22s %-10s %-28s", id, name, getRole(), email);
    }
}
