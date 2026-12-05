package com.mosioj.entrainements.entities;

import com.google.gson.annotations.Expose;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 7850514070863185385L;

    @Expose
    private Long id;

    @Expose
    private String email;

    private String name;

    private String password;

    @Expose
    private Set<UserRole> roles = new HashSet<>();

    @Expose
    private LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    protected User() {
    }

    public User(String email, String password) {
        this.email = email;
        this.password = password;
        this.roles = new HashSet<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User setPassword(String password) {
        this.password = password;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public void setRoles(Set<UserRole> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }

    public void addRole(UserRole role) {
        if (roles == null) {
            roles = new HashSet<>();
        }
        roles.add(role);
    }

    @Override
    public String toString() {
        return email;
    }
}