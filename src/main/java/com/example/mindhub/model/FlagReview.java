package com.example.mindhub.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// The review form of a risk flag
public class FlagReview {
    private int id;

    @NotBlank(message = "Justification is required.")
    @Size(max = 500, message = "Justification must be 500 characters or less.")
    private String justification;

    @Pattern(regexp = "False Positive|Confirmed Risk", message = "Select a decision.")
    private String decision = "False Positive";

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }
}
