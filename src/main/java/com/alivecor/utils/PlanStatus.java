package com.alivecor.utils;

public enum PlanStatus {
    ACTIVE, EXPIRED, FUTURE;

    static
    {
        ACTIVE.value = "Active";
        EXPIRED.value = "Expire";
        FUTURE.value = "Future";
    }
    private String value;
    public String getValue() {
        return value;
    }
}