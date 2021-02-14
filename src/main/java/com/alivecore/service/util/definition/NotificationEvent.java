package com.alivecore.service.util.definition;

public enum NotificationEvent {

    NEW_RECORDING, NO_MAJOR_ANORMALITY, MEET_YOUR_DOCTOR, EMERGENCY_CARDIAC_CONSULTATION, ALERT;

    private String code;

    private String value;

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    static {
        NEW_RECORDING.code = "EV-001";
        NEW_RECORDING.value = "newRecording";

        NO_MAJOR_ANORMALITY.code = "EV-002";
        NO_MAJOR_ANORMALITY.value = "No major abnormality requiring immediate medical attention";

        MEET_YOUR_DOCTOR.code = "EV-003";
        MEET_YOUR_DOCTOR.value = "Meet your Doctor for checkup";

        EMERGENCY_CARDIAC_CONSULTATION.code = "EV-004";
        EMERGENCY_CARDIAC_CONSULTATION.value = "Emergency cardiac consultation needed. Our cardiologist will advise";

        ALERT.code = "EV-005";
        ALERT.value = "Alert";
    }
}
