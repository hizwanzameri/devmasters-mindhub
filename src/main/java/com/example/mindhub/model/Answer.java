package com.example.mindhub.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class Answer {
    private int number;

    @NotNull(message = "Select an answer, or skip this question for now.")
    @Min(value = 0, message = "Select a valid answer.")
    @Max(value = 3, message = "Select a valid answer.")
    private Integer score;

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
