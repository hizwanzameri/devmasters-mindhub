package com.example.mindhub.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// The sign in form
public class Login {
    @NotBlank(message = "Email is required.")
    private String email;

    @NotBlank(message = "Password is required.")
    @Size(max = 100, message = "Password must be 100 characters or less.")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
