package com.example.mindhub.service;

import org.springframework.stereotype.Component;

// Mock email: prints the message in the server console. Replace with a real mail server later,
// because anyone who can read the console can use the links.
@Component
public class EmailService {
    public void send(String email, String subject, String link) {
        System.out.println("[MOCK EMAIL] To: " + email + " | " + subject + " | " + link);
    }
}
