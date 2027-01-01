package com.example.mindhub.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

import com.example.mindhub.model.Registration;
import com.example.mindhub.model.User;

// Keeps the users in memory. Replace the list with a DAO when the database is added.
@Component
public class UserService {
    private static final int MAX_FAILED_LOGINS = 3;
    private static final int LOCK_MINUTES = 15;
    private static final int RESET_MINUTES = 30;

    private final PasswordService passwordService;
    private final List<User> users = new CopyOnWriteArrayList<>();
    private int nextId = 1;

    public UserService(PasswordService passwordService) {
        this.passwordService = passwordService;

        // Demo accounts for testing only. Remove them when the database is added.
        addDemoUser("Admin", "admin@mindhub.test", "admin", "Admin1234");
        addDemoUser("Aina", "student@mindhub.test", "student", "Student1234");
        addDemoUser("John Doe", "professional@mindhub.test", "professional", "Professional1234");
    }

    private void addDemoUser(String name, String email, String role, String password) {
        User user = new User(name, email, role, passwordService.hash(password));
        user.setVerified(true);
        add(user);
    }

    private void add(User user) {
        user.setId(nextId++);
        users.add(user);
    }

    // Only students register here. Returns null if the email is already used.
    public synchronized User register(Registration registration) {
        if (findByEmail(registration.getEmail()) != null) {
            return null;
        }

        User user = new User(
                registration.getName().trim(),
                registration.getEmail(),
                "student",
                passwordService.hash(registration.getPassword()));
        user.setVerifyToken(UUID.randomUUID().toString());
        add(user);
        return user;
    }

    public synchronized boolean verify(String token) {
        for (User user : users) {
            if (token.equals(user.getVerifyToken())) {
                user.setVerified(true);
                user.setVerifyToken(null);
                return true;
            }
        }

        return false;
    }

    // Throws an exception with the message for the user if the login is not allowed
    public User login(String email, String password) {
        User user = findByEmail(email.trim());

        if (user == null) {
            throw new IllegalStateException("Wrong Email or Password!");
        }

        synchronized (user) {
            LocalDateTime now = LocalDateTime.now();

            if (user.getLockedUntil() != null && now.isBefore(user.getLockedUntil())) {
                long minutes = Duration.between(now, user.getLockedUntil()).toMinutes() + 1;
                throw new IllegalStateException(
                        "Too many failed logins. Try again in " + minutes + " minute(s).");
            }

            if (!passwordService.matches(password, user.getPasswordHash())) {
                user.setFailedLogins(user.getFailedLogins() + 1);

                if (user.getFailedLogins() >= MAX_FAILED_LOGINS) {
                    user.setFailedLogins(0);
                    user.setLockedUntil(now.plusMinutes(LOCK_MINUTES));
                    throw new IllegalStateException(
                            "Too many failed logins. Try again in " + LOCK_MINUTES + " minute(s).");
                }

                throw new IllegalStateException("Wrong Email or Password!");
            }

            if (!user.isVerified()) {
                throw new IllegalStateException("Confirm your account using the link in your email first.");
            }

            user.setFailedLogins(0);
            return user;
        }
    }

    // Returns null if there is no account with this email
    public synchronized User startPasswordReset(String email) {
        User user = findByEmail(email.trim());

        if (user != null) {
            user.setResetToken(UUID.randomUUID().toString());
            user.setResetExpires(LocalDateTime.now().plusMinutes(RESET_MINUTES));
        }

        return user;
    }

    public boolean isResetTokenValid(String token) {
        return findByResetToken(token) != null;
    }

    // The link only works once
    public synchronized boolean resetPassword(String token, String password) {
        User user = findByResetToken(token);

        if (user == null) {
            return false;
        }

        user.setPasswordHash(passwordService.hash(password));
        user.setResetToken(null);
        user.setVerified(true); // the reset link also proves that the email is theirs
        user.setLockedUntil(null);
        user.setFailedLogins(0);
        return true;
    }

    // Used by the other modules. Returns null if the user does not exist.
    public User getUser(int id) {
        return users.stream()
                .filter(user -> user.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Role: admin, student or professional
    public List<User> getUsers(String role) {
        return users.stream()
                .filter(user -> user.getRole().equals(role))
                .toList();
    }

    private User findByEmail(String email) {
        return users.stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    private User findByResetToken(String token) {
        return users.stream()
                .filter(user -> user.getResetToken() != null && user.getResetToken().equals(token))
                .filter(user -> LocalDateTime.now().isBefore(user.getResetExpires()))
                .findFirst()
                .orElse(null);
    }
}
