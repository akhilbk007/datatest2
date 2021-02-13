package com.alivecore.service.util.definition;

public enum NotificationEvent {

    NEW_RECORDING, NO_MAJOR_ANORMALITY, MEET_YOUR_DOCTOR, EMERGENCY_CARDIAC_CONSULTATION, ALERT;

    private String value;

    public String getValue() {
        return value;
    }

    static {
        NEW_RECORDING.value = "EV-001";
        NO_MAJOR_ANORMALITY.value = "EV-002";
        MEET_YOUR_DOCTOR.value = "EV-003";
        EMERGENCY_CARDIAC_CONSULTATION.value = "EV-004";
        ALERT.value = "EV-005";
    }
}
