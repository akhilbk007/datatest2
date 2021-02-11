package com.alivecore.service.data.db.model;

import javax.persistence.*;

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

    public EcgHistory() {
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



    @Override
    public String toString() {
        return "EcgHistory{" +
            "id=" + id +
            ", patientId='" + patientId + '\'' +
            ", timestamp=" + timestamp +
            ", deviceSerial='" + deviceSerial + '\'' +
            '}';
    }
}
