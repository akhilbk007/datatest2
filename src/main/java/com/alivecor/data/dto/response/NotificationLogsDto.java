package com.alivecor.data.dto.response;

import com.alivecor.data.db.model.NotificationLogs;
import com.alivecor.utils.Notification;

public class NotificationLogsDto {

    private Long patientProfileId;
    private String recordingId;
    private String status;
    private Notification notification;

    public NotificationLogsDto()
    {

    }
    public NotificationLogsDto(NotificationLogs notificationLogs)
    {
        this.patientProfileId =notificationLogs.getPatientProfile().getId();
        this.recordingId=notificationLogs.getRecordingId();
        this.status=notificationLogs.getStatus();
        this.notification=notificationLogs.getNotification();
    }


    public Long getPatientProfileId() {
        return patientProfileId;
    }

    public void setPatientProfileId(Long patientProfileId) {
        this.patientProfileId = patientProfileId;
    }

    public String getRecordingId() {
        return recordingId;
    }

    public void setRecordingId(String recordingId) {
        this.recordingId = recordingId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Notification getNotification() {
        return notification;
    }

    @Override
    public String toString() {
        return "NotificationLogsDto{" +
                "id=" + patientProfileId +
                ", recordingId='" + recordingId + '\'' +
                ", status='" + status + '\'' +
                ", notification=" + notification +
                '}';
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }


}
