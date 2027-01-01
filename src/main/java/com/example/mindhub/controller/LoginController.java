package com.example.mindhub.controller;

import com.example.mindhub.model.Login;
import com.example.mindhub.model.PasswordReset;
import com.example.mindhub.model.User;
import com.example.mindhub.service.EmailService;
import com.example.mindhub.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// UC002: Login to Platform
@Controller
public class LoginController {
    private final UserService userService;
    private final EmailService emailService;

    public LoginController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/")
    public String showHome() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String showLoginForm(HttpSession session, Model model) {
        if (session.getAttribute("role") != null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("login", new Login());
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("login") Login login,
            BindingResult bindingResult,
            HttpServletRequest request) {

        if (bindingResult.hasErrors()) {
            return "login";
        }

        User user;

        try {
            user = userService.login(login.getEmail(), login.getPassword());
        } catch (IllegalStateException exception) {
            bindingResult.rejectValue("password", "login.failed", exception.getMessage());
            return "login";
        }

        // Start a new session so nothing is left from the previous user
        request.getSession().invalidate();
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getName());
        session.setAttribute("role", user.getRole());

        return "redirect:/dashboard";
    }

    // The UTMDigital single sign-on is not connected yet
    @GetMapping("/login/utmid")
    public String showUtmIdLogin(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("notice",
                "UTMID login is not available yet. Please use your email and password.");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // Uses the email typed in the login form
    @PostMapping("/forgot-password")
    public String sendResetLink(
            @ModelAttribute("login") Login login,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (login.getEmail() == null || login.getEmail().isBlank()) {
            bindingResult.rejectValue("email", "email.required", "Enter your email to reset the password.");
            return "login";
        }

        User user = userService.startPasswordReset(login.getEmail());

        if (user != null) {
            String link = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/reset-password")
                    .queryParam("token", user.getResetToken())
                    .toUriString();
            emailService.send(user.getEmail(), "Reset your MindHub password", link);
        }

        // Same answer for unknown emails, so this page does not show who has an account
        redirectAttributes.addFlashAttribute("resetSent", true);
        return "redirect:/login";
    }

    @GetMapping("/reset-password")
    public String showResetForm(
            @RequestParam("token") String token,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!userService.isResetTokenValid(token)) {
            return resetLinkExpired(redirectAttributes);
        }

        PasswordReset passwordReset = new PasswordReset();
        passwordReset.setToken(token);
        model.addAttribute("passwordReset", passwordReset);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processReset(
            @Valid @ModelAttribute("passwordReset") PasswordReset passwordReset,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "reset-password";
        }

        if (!userService.resetPassword(passwordReset.getToken(), passwordReset.getPassword())) {
            return resetLinkExpired(redirectAttributes);
        }

        redirectAttributes.addFlashAttribute("notice", "Password changed. Please log in.");
        return "redirect:/login";
    }

    private String resetLinkExpired(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("notice", "This reset link has expired. Please request a new one.");
        return "redirect:/login";
    }
}
