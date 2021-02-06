package com.alivecore.service.api.entity;

public class Recording {

    private String eventType;
    private String recordingId;
    private String  patientId;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getRecordingId() {
        return recordingId;
    }

    public void setRecordingId(String recordingId) {
        this.recordingId = recordingId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    @Override
    public String toString() {
        return "Recording{" +
                "eventType='" + eventType + '\'' +
                ", recordingId='" + recordingId + '\'' +
                ", patientId='" + patientId + '\'' +
                '}';
    }
}
