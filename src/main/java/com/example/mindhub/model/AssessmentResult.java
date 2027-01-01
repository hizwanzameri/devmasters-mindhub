package com.example.mindhub.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class AssessmentResult {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH);

    public record Scale(String name, int score, String level) {
        public static final int MAX_SCORE = 42;

        public int percent() {
            return Math.round(score * 100f / MAX_SCORE);
        }
    }

    private final int id;
    private final LocalDate date;
    private final List<Scale> scales;

    public AssessmentResult(int id, LocalDate date, List<Scale> scales) {
        this.id = id;
        this.date = date;
        this.scales = List.copyOf(scales);
    }

    public int getId() {
        return id;
    }

    public String getFormattedDate() {
        return date.format(DATE_FORMAT);
    }

    public List<Scale> getScales() {
        return scales;
    }
}
