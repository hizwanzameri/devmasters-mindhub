package com.example.mindhub.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class RiskFlag {
    public static final String CHATBOT = "Chatbot trigger";
    public static final String ASSESSMENT = "Assessment score";
    public static final String PENDING = "Pending";

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a", Locale.ENGLISH);

    private int id;
    private final String studentName;
    private final String source;
    private final String reason;
    private final LocalDateTime flaggedAt;
    private boolean notified;
    private String status = PENDING;
    private String justification;
    private String reviewedBy;

    public RiskFlag(String studentName, String source, String reason, LocalDateTime flaggedAt) {
        this.studentName = studentName;
        this.source = source;
        this.reason = reason;
        this.flaggedAt = flaggedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSource() {
        return source;
    }

    public String getReason() {
        return reason;
    }

    public String getFormattedTime() {
        return flaggedAt.format(TIME_FORMAT);
    }

    // True after an administrator has closed the "new student flagged" popup
    public boolean isNotified() {
        return notified;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public boolean isPending() {
        return PENDING.equals(status);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
}
