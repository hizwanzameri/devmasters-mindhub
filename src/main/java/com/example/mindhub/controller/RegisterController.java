package com.example.mindhub.controller;

import com.example.mindhub.model.Registration;
import com.example.mindhub.model.User;
import com.example.mindhub.service.EmailService;
import com.example.mindhub.service.UserService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// UC001: Register Account (student)
@Controller
public class RegisterController {
    private final UserService userService;
    private final EmailService emailService;

    public RegisterController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registration", new Registration());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(
            @Valid @ModelAttribute("registration") Registration registration,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        User user = userService.register(registration);

        if (user == null) {
            return "redirect:/register/exists";
        }

        String link = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/register/verify")
                .queryParam("token", user.getVerifyToken())
                .toUriString();
        emailService.send(user.getEmail(), "Confirm your MindHub account", link);

        return "redirect:/register/success";
    }

    @GetMapping("/register/success")
    public String showSuccess(Model model) {
        return showMessage(model, true, "Registration Successful",
                "Registration successful. Please check your email to confirm your account.", "Back to MindHub");
    }

    @GetMapping("/register/exists")
    public String showEmailExists(Model model) {
        return showMessage(model, false, "Email Registered",
                "Email already registered. Please login instead.", "Back to Login");
    }

    @GetMapping("/register/verify")
    public String verifyEmail(@RequestParam("token") String token, Model model) {
        if (!userService.verify(token)) {
            return showMessage(model, false, "Link Not Valid",
                    "This link was already used or is not valid. Please try to log in.", "Back to Login");
        }

        return showMessage(model, true, "Email is Verified.",
                "Your account has been verified by email. Please continue to log in.", "Back to Login");
    }

    private String showMessage(Model model, boolean success, String title, String message, String buttonText) {
        model.addAttribute("success", success);
        model.addAttribute("title", title);
        model.addAttribute("message", message);
        model.addAttribute("buttonText", buttonText);
        return "account-message";
    }
}
