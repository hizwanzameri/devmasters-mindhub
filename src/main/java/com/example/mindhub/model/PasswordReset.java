package com.example.mindhub.model;

import jakarta.validation.constraints.Pattern;

// The new password form, opened from the link in the reset email
public class PasswordReset {
    private String token;

    @Pattern(regexp = Registration.PASSWORD_PATTERN,
            message = "Invalid Password Format. Use at least 8 characters with a letter and a number.")
    private String password = "";

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
