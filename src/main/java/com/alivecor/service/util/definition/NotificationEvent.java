package com.alivecor.service.util.definition;

public enum NotificationEvent {

    NEW_RECORDING, NO_MAJOR_ANORMALITY, MEET_YOUR_DOCTOR, EMERGENCY_CARDIAC_CONSULTATION, ALERT;

    private String code;

    private String shortValue;

    private String value;

    private String mailSubject;

    private String shortValueNew;

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String getShortValue() {
        return shortValue;
    }

    public String getShortValueNew() {
        return shortValueNew;
    }

    public String getMailSubject() {
        return mailSubject;
    }

    static {
        NEW_RECORDING.code = "EV-001";
        NEW_RECORDING.value = "newRecording";
        NEW_RECORDING.mailSubject = "Acknowledgement of receipt of ECG";

        NO_MAJOR_ANORMALITY.code = "EV-002";
        NO_MAJOR_ANORMALITY.value = "No major abnormality requiring immediate medical attention";
        NO_MAJOR_ANORMALITY.shortValue = "no major abnormality";
        NO_MAJOR_ANORMALITY.shortValueNew = "no major abnormality";
        NO_MAJOR_ANORMALITY.mailSubject = "No major abnormality found";

        MEET_YOUR_DOCTOR.code = "EV-003";
        MEET_YOUR_DOCTOR.value = "Meet your Doctor for checkup";
        MEET_YOUR_DOCTOR.shortValue = "checkup";
        MEET_YOUR_DOCTOR.shortValueNew = "consult your treating doctor";
        MEET_YOUR_DOCTOR.mailSubject = "Meet your doctor for checkup";

        EMERGENCY_CARDIAC_CONSULTATION.code = "EV-004";
        EMERGENCY_CARDIAC_CONSULTATION.value = "Emergency cardiac consultation needed. Our cardiologist will advise";
        EMERGENCY_CARDIAC_CONSULTATION.shortValue = "emergency cardiac";
        EMERGENCY_CARDIAC_CONSULTATION.shortValueNew = "rush to closest er";
        EMERGENCY_CARDIAC_CONSULTATION.mailSubject = "Emergency cardiac consultation needed";

        ALERT.code = "EV-005";
        ALERT.value = "Alert";
        ALERT.mailSubject = "Subscription pack coming to an end";
    }
}

