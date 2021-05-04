package com.alivecor.utils;

public enum Notification {
    EMAIL,SMS;
    static
    {
        EMAIL.value="EMAIL";
        SMS.value="SMS";
    }
    private String value;
    public String getValue() {
        return value;
    }

    }
