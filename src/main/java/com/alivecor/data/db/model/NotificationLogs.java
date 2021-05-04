package com.alivecor.data.db.model;

import com.alivecor.utils.Notification;

import javax.persistence.*;

@Entity
@Table(name = "notification_logs")
public class NotificationLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private PatientProfile patientProfile;
    @Column(name = "ecg_recording_id")
    private String recordingId;
    @Column(name = "status")
    private String status;
    @Enumerated(EnumType.STRING)
    private Notification notification;


    public NotificationLogs() {

    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PatientProfile getPatientProfile() {
        return patientProfile;
    }

    public void setPatientProfile(PatientProfile patientProfile) {
        this.patientProfile = patientProfile;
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

    public void setNotification(Notification notification) {
        this.notification = notification;
    }

    @Override
    public String toString() {
        return "NotificationLogs{" +
                "id=" + id +
                ", patientProfile=" + patientProfile +
                ", recordingId=" + recordingId +
                ", status='" + status + '\'' +
                ", notification=" + notification +
                '}';
    }
}
