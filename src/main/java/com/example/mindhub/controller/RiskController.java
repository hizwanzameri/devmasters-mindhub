package com.example.mindhub.controller;

import com.example.mindhub.model.FlagReview;
import com.example.mindhub.model.Page;
import com.example.mindhub.model.RiskFlag;
import com.example.mindhub.service.RiskService;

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

// UC015: Flag At-Risk Student (admin). AdminFilter blocks everyone else.
@Controller
public class RiskController {
    private static final int PAGE_SIZE = 7;

    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    @GetMapping("/admin/risks")
    public String showRisks(
            @RequestParam(name = "source", defaultValue = "") String source,
            @RequestParam(name = "status", defaultValue = "") String status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "reviewId", required = false) Integer reviewId,
            Model model) {

        addList(model, source, status, page);
        RiskFlag flag = reviewId == null ? null : riskService.getFlag(reviewId);

        if (flag != null && flag.isPending()) {
            FlagReview review = new FlagReview();
            review.setId(flag.getId());
            model.addAttribute("review", review);
            model.addAttribute("flagToReview", flag);
        } else {
            model.addAttribute("newFlag", riskService.getNewFlag());
        }

        return "admin-risk-list";
    }

    @PostMapping("/admin/risks/skip")
    public String skipNewFlag(@RequestParam("id") int id) {
        riskService.skip(id);
        return "redirect:/admin/risks";
    }

    @PostMapping("/admin/risks/review")
    public String processReview(
            @Valid @ModelAttribute("review") FlagReview review,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        RiskFlag flag = riskService.getFlag(review.getId());

        if (bindingResult.hasErrors() && flag != null) {
            addList(model, "", "", 1);
            model.addAttribute("flagToReview", flag);
            return "admin-risk-list";
        }

        boolean saved = riskService.review(review, (String) session.getAttribute("userName"));
        redirectAttributes.addFlashAttribute("message",
                saved ? "Review submitted." : "This flag was already reviewed.");
        return "redirect:/admin/risks";
    }

    private void addList(Model model, String source, String status, int page) {
        model.addAttribute("source", source);
        model.addAttribute("status", status);
        model.addAttribute("page", Page.of(riskService.getFlags(source, status), page, PAGE_SIZE));
    }
}
