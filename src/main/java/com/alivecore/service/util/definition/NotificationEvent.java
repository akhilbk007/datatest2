package com.alivecore.service.util.definition;

public enum NotificationEvent {

    NEW_RECORDING, NO_MAJOR_ANORMALITY, MEET_YOUR_DOCTOR, EMERGENCY_CARDIAC_CONSULTATION, ALERT;

    private String code;

    private String shortValue;

    private String value;

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String getShortValue() {
        return shortValue;
    }

    static {
        NEW_RECORDING.code = "EV-001";
        NEW_RECORDING.value = "newRecording";

        NO_MAJOR_ANORMALITY.code = "EV-002";
        NO_MAJOR_ANORMALITY.value = "No major abnormality requiring immediate medical attention";
        NO_MAJOR_ANORMALITY.shortValue = "no major abnormality";

        MEET_YOUR_DOCTOR.code = "EV-003";
        MEET_YOUR_DOCTOR.value = "Meet your Doctor for checkup";
        MEET_YOUR_DOCTOR.shortValue = "checkup";

        EMERGENCY_CARDIAC_CONSULTATION.code = "EV-004";
        EMERGENCY_CARDIAC_CONSULTATION.value = "Emergency cardiac consultation needed. Our cardiologist will advise";
        EMERGENCY_CARDIAC_CONSULTATION.shortValue = "emergency cardiac";

        ALERT.code = "EV-005";
        ALERT.value = "Alert";
    }
}
