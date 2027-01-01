package com.example.mindhub.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.mindhub.model.AssessmentResult;
import com.example.mindhub.model.FlagReview;
import com.example.mindhub.model.RiskFlag;

// Keeps the risk flags in memory, newest first. Replace the list with a DAO when the database is added.
@Component
public class RiskService {
    private static final List<String> RISK_LEVELS = List.of("Severe", "Extremely Severe");
    private static final List<String> RISK_KEYWORDS = List.of(
            "suicide", "kill myself", "end my life", "want to die", "self harm", "hurt myself", "bunuh diri");

    private final List<RiskFlag> flags = new CopyOnWriteArrayList<>();
    private int nextId = 1;

    public RiskService() {
        // Sample flags from the design
        LocalDateTime time = LocalDateTime.of(2025, 2, 1, 8, 0);
        add(new RiskFlag("Student 12", RiskFlag.CHATBOT, "Risk keyword in chatbot message", time));

        for (int number : new int[] {8, 67, 145, 211, 4, 3, 1}) {
            add(new RiskFlag("Student " + number, RiskFlag.ASSESSMENT, "Unhealthy Score Average", time));
        }

        flags.forEach(flag -> flag.setNotified(true));
    }

    private synchronized void add(RiskFlag flag) {
        flag.setId(nextId++);
        flags.add(0, flag);
    }

    // Called after a student completes the self-assessment
    public boolean checkAssessment(String studentName, AssessmentResult result) {
        String reason = result.getScales().stream()
                .filter(scale -> RISK_LEVELS.contains(scale.level()))
                .map(scale -> scale.name() + ": " + scale.level())
                .collect(Collectors.joining(", "));

        if (reason.isEmpty()) {
            return false;
        }

        add(new RiskFlag(studentName, RiskFlag.ASSESSMENT, reason, LocalDateTime.now()));
        return true;
    }

    // To be called by the chatbot module for every student message. The message itself is not saved.
    public boolean checkChatMessage(String studentName, String message) {
        String text = message.toLowerCase(Locale.ENGLISH).replaceAll("[^\\p{L}]+", " ");

        if (RISK_KEYWORDS.stream().noneMatch(text::contains)) {
            return false;
        }

        add(new RiskFlag(studentName, RiskFlag.CHATBOT, "Risk keyword in chatbot message", LocalDateTime.now()));
        return true;
    }

    // An empty source or status means no filter
    public List<RiskFlag> getFlags(String source, String status) {
        return flags.stream()
                .filter(flag -> source.isEmpty() || source.equals(flag.getSource()))
                .filter(flag -> status.isEmpty() || status.equals(flag.getStatus()))
                .toList();
    }

    public RiskFlag getFlag(int id) {
        return flags.stream()
                .filter(flag -> flag.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // The newest flag that no administrator has seen yet, or null
    public RiskFlag getNewFlag() {
        return flags.stream()
                .filter(flag -> flag.isPending() && !flag.isNotified())
                .findFirst()
                .orElse(null);
    }

    public void skip(int id) {
        RiskFlag flag = getFlag(id);

        if (flag != null) {
            flag.setNotified(true);
        }
    }

    // Returns false if the flag does not exist or was already reviewed
    public synchronized boolean review(FlagReview review, String reviewedBy) {
        RiskFlag flag = getFlag(review.getId());

        if (flag == null || !flag.isPending()) {
            return false;
        }

        flag.setJustification(review.getJustification().trim());
        flag.setReviewedBy(reviewedBy);
        flag.setNotified(true);
        flag.setStatus(review.getDecision());
        return true;
    }
}
