package com.alivecor.data.db.model;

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

   /* @ManyToOne
    private User user;*/

    public PatientTopupHistory() {
    }

    public PatientTopupHistory(Long id, PatientConnection patientConnection, Integer ecgTopup,
                               Date topupTimestamp ) {
        this.id = id;
        this.patientConnection = patientConnection;
        this.ecgTopup = ecgTopup;
        this.topupTimestamp = topupTimestamp;
     //   this.user = user;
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

  /*  public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }*/

    @Override
    public String toString() {
        return "PatientTopup{" +
            "id=" + id +
            ", patientConnection=" + patientConnection +
            ", ecgTopup=" + ecgTopup +
            ", topupTimestamp=" + topupTimestamp +
           // ", user=" + user +
            '}';
    }
}
