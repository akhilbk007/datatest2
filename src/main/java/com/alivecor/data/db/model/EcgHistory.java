package com.alivecor.data.db.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "ecg_history")
public class EcgHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id")
    private String patientId;

    @Column(name = "timestamp")
    private long timestamp;

    @Column(name = "device_serial")
    private String deviceSerial;

    /*@ManyToOne(targetEntity = ConnectionPlan.class, optional = false, fetch = FetchType.EAGER)
   @JoinColumn(name = "region_id", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
    private int planId;*/

    @ManyToOne
    private ConnectionPlan plan;

    @Temporal(TemporalType.TIMESTAMP)
    private Date creationDate;

    public String getRecordingId() {
        return recordingId;
    }

    public void setRecordingId(String recordingId) {
        this.recordingId = recordingId;
    }

    @Column(name = "recording_id")
    private String recordingId;

    @ManyToOne
    private PatientConnection patientConnection;

    private String refNo;

    public EcgHistory() {
    }

    public EcgHistory(Long id, String patientId, long timestamp, String deviceSerial,
                      ConnectionPlan plan, Date creationDate, String recordingId,
                      PatientConnection patientConnection, String refNo) {
        this.id = id;
        this.patientId = patientId;
        this.timestamp = timestamp;
        this.deviceSerial = deviceSerial;
        this.plan = plan;
        this.creationDate = creationDate;
        this.recordingId = recordingId;
        this.patientConnection = patientConnection;
        this.refNo = refNo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getDeviceSerial() {
        return deviceSerial;
    }

    public void setDeviceSerial(String deviceSerial) {
        this.deviceSerial = deviceSerial;
    }

    public ConnectionPlan getPlan() {
        return plan;
    }

    public void setPlan(ConnectionPlan plan) {
        this.plan = plan;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public PatientConnection getPatientConnection() {
        return patientConnection;
    }

    public void setPatientConnection(PatientConnection patientConnection) {
        this.patientConnection = patientConnection;
    }

    public String getRefNo() {
        return refNo;
    }

    public void setRefNo(String refNo) {
        this.refNo = refNo;
    }

    @Override
    public String toString() {
        return "EcgHistory{" +
            "id=" + id +
            ", patientId='" + patientId + '\'' +
            ", timestamp=" + timestamp +
            ", deviceSerial='" + deviceSerial + '\'' +
            ", plan=" + plan +
            ", creationDate=" + creationDate +
            ", recordingId='" + recordingId + '\'' +
            ", patientConnection=" + patientConnection +
            ", refNo='" + refNo + '\'' +
            '}';
    }
}
