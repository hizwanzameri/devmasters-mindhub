package com.example.mindhub.controller;

import com.example.mindhub.model.AssessmentResult;
import com.example.mindhub.model.Page;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

// UC005: View Self-Assessment Results (student)
@Controller
public class ResultController {
    private static final int PAGE_SIZE = 3;

    @GetMapping("/results")
    public String showResults(
            @RequestParam(name = "page", defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        model.addAttribute("page", Page.of(getResults(session), page, PAGE_SIZE));
        return "result-list";
    }

    @GetMapping("/results/view")
    public String showResult(
            @RequestParam("id") int id,
            HttpSession session,
            Model model) {

        for (AssessmentResult result : getResults(session)) {
            if (result.getId() == id) {
                model.addAttribute("result", result);
                return "result-view";
            }
        }

        return "redirect:/results/error";
    }

    @GetMapping("/results/error")
    public String showResultError(Model model) {
        model.addAttribute("message", "Unable to load your results. Check your connection and try again.");
        model.addAttribute("retryUrl", "/results");
        return "load-error";
    }

    // Results stay in the session, so students only see their own.
    // Replace with a DAO when the database is added.
    @SuppressWarnings("unchecked")
    static List<AssessmentResult> getResults(HttpSession session) {
        List<AssessmentResult> results = (List<AssessmentResult>) session.getAttribute("results");
        return results == null ? new ArrayList<>() : results;
    }
}
