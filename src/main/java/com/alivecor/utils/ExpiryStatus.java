package com.alivecor.utils;

public enum ExpiryStatus {
    ALREADY_EXPIRED, NEARING_EXPIRY, GOOD_TO_CONTINUE;

    static {
        ALREADY_EXPIRED.value = "Already Expired";
        NEARING_EXPIRY.value = "Nearing expiry";
        GOOD_TO_CONTINUE.value = "Good to continue";
    }

    private String value;

    public String getValue() {
        return value;
    }
}
