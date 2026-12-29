package com.mendly.auth_user_service.dto;

import com.mendly.auth_user_service.entity.Role;

public class LoginResponse {

    private Long id;
    private String token;
    private String fullName;
    private String email;
    private Role role;

    public LoginResponse(Long id, String token, String fullName,
                         String email, Role role) {
        this.id = id;
        this.token = token;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}