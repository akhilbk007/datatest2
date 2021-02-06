package com.alivecore.service.api.entity;

public class Participant {

    private String eventType;
    private String customParticipantId;
    private String patientId;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getCustomParticipantId() {
        return customParticipantId;
    }

    public void setCustomParticipantId(String customParticipantId) {
        this.customParticipantId = customParticipantId;
    }

    public String getPatientId() {
        return patientId;
    }

    @Override
    public String toString() {
        return "Participant{" +
                "eventType='" + eventType + '\'' +
                ", customParticipantId='" + customParticipantId + '\'' +
                ", patientId='" + patientId + '\'' +
                '}';
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }


}
