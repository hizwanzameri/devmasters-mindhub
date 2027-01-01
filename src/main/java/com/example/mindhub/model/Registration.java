package com.example.mindhub.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// The register form
public class Registration {
    public static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    public static final String PASSWORD_PATTERN = "(?=.*[A-Za-z])(?=.*[0-9]).{8,100}";

    @NotBlank(message = "Full name is required.")
    @Size(max = 100, message = "Full name must be 100 characters or less.")
    private String name;

    @Pattern(regexp = EMAIL_PATTERN, message = "Invalid Email Format")
    @Size(max = 100, message = "Email must be 100 characters or less.")
    private String email = "";

    @Pattern(regexp = PASSWORD_PATTERN,
            message = "Invalid Password Format. Use at least 8 characters with a letter and a number.")
    private String password = "";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
