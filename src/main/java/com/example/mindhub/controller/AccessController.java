package com.example.mindhub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Shown for every 403 error (see error-page in web.xml)
@Controller
public class AccessController {

    @GetMapping("/access-denied")
    public String showAccessDenied(Model model) {
        model.addAttribute("message", "You do not have permission to open this page.");
        model.addAttribute("retryUrl", "/dashboard");
        model.addAttribute("buttonText", "Back to Dashboard");
        return "load-error";
    }
}
