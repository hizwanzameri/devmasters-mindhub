package com.example.mindhub.model;

import jakarta.validation.constraints.AssertTrue;

public class Consent {
    @AssertTrue(message = "Agree to the terms before starting the assessment.")
    private boolean agreed;

    public boolean isAgreed() {
        return agreed;
    }

    public void setAgreed(boolean agreed) {
        this.agreed = agreed;
    }
}
