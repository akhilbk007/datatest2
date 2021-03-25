package com.alivecor.data.db.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "patient_topup_history")
public class PatientTopupHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private PatientConnection patientConnection;

    private Integer ecgTopup;

    @Temporal(TemporalType.TIMESTAMP)
    private Date topupTimestamp;

    @ManyToOne
    private User operator;

    @Temporal(TemporalType.TIMESTAMP)
    private Date expireTimestamp;

    public PatientTopupHistory() {
    }

    public PatientTopupHistory(Long id, PatientConnection patientConnection, Integer ecgTopup, Date topupTimestamp,
                               User user, Date expireTimestamp) {
        this.id = id;
        this.patientConnection = patientConnection;
        this.ecgTopup = ecgTopup;
        this.topupTimestamp = topupTimestamp;
        this.operator = user;
        this.expireTimestamp = expireTimestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PatientConnection getPatientConnection() {
        return patientConnection;
    }

    public void setPatientConnection(PatientConnection patientConnection) {
        this.patientConnection = patientConnection;
    }

    public Integer getEcgTopup() {
        return ecgTopup;
    }

    public void setEcgTopup(Integer ecgTopup) {
        this.ecgTopup = ecgTopup;
    }

    public Date getTopupTimestamp() {
        return topupTimestamp;
    }

    public void setTopupTimestamp(Date topupTimestamp) {
        this.topupTimestamp = topupTimestamp;
    }

    public User getUser() {
        return operator;
    }

    public void setUser(User user) {
        this.operator = user;
    }

    public Date getExpireTimestamp() {
        return expireTimestamp;
    }

    public void setExpireTimestamp(Date expireTimestamp) {
        this.expireTimestamp = expireTimestamp;
    }

    @Override
    public String toString() {
        return "PatientTopupHistory{" +
            "id=" + id +
            ", patientConnection=" + patientConnection +
            ", ecgTopup=" + ecgTopup +
            ", topupTimestamp=" + topupTimestamp +
            ", operator=" + operator +
            ", expireTimestamp=" + expireTimestamp +
            '}';
    }
}