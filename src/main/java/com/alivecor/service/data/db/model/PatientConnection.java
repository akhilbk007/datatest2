package com.alivecor.service.data.db.model;

import com.alivecor.service.util.definition.PlanStatus;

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
@Table(name = "patient_connection")
public class PatientConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id")
    private String patientId;

    @Column(name = "start_date")
    private long startDate;

    @Column(name = "ecg_consumed")
    private int ecgConsumed;

    @Column(name = "ecg_left")
    private int ecgLeft;

//    @ManyToOne(targetEntity = ConnectionPlan.class, optional = false, fetch = FetchType.EAGER)
//    @JoinColumn(name = "region_id", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
//    long planId;

    @ManyToOne
    ConnectionPlan plan;

   /* @ManyToOne
    ConnectionPlan plan;*/

    @Column(name = "connection_status")
    boolean connectionStatus;

    @Column(name = "end_date")
    private long endDate;

    @ManyToOne
    private PatientProfile patientProfile;

    private PlanStatus status;

    private Integer ecgFromPlan;

    @Temporal(TemporalType.TIMESTAMP)
    private Date startDateTimestamp;

    @Temporal(TemporalType.TIMESTAMP)
    private Date endDateTimestamp;

    public PatientConnection() {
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

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
    }

    public int getEcgConsumed() {
        return ecgConsumed;
    }

    public void setEcgConsumed(int ecgConsumed) {
        this.ecgConsumed = ecgConsumed;
    }

    public int getEcgLeft() {
        return ecgLeft;
    }

    public void setEcgLeft(int ecgLeft) {
        this.ecgLeft = ecgLeft;
    }

    /*public long getPlanId() {
        return planId;
    }

    public void setPlanId(long planId) {
        this.planId = planId;
    }*/

    public ConnectionPlan getPlan() {
        return plan;
    }

    public void setPlan(ConnectionPlan plan) {
        this.plan = plan;
    }


    public boolean isActive() {
        return connectionStatus;
    }

    public void setActive(boolean active) {
        connectionStatus = active;
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
    }

    public boolean isConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(boolean connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public PatientProfile getPatientProfile() {
        return patientProfile;
    }

    public void setPatientProfile(PatientProfile patientProfile) {
        this.patientProfile = patientProfile;
    }

    public PlanStatus getStatus() {
        return status;
    }

    public void setStatus(PlanStatus status) {
        this.status = status;
    }

    public Integer getEcgFromPlan() {
        return ecgFromPlan;
    }

    public void setEcgFromPlan(Integer ecgFromPlan) {
        this.ecgFromPlan = ecgFromPlan;
    }

    public Date getStartDateTimestamp() {
        return startDateTimestamp;
    }

    public void setStartDateTimestamp(Date startDateTimestamp) {
        this.startDateTimestamp = startDateTimestamp;
    }

    public Date getEndDateTimestamp() {
        return endDateTimestamp;
    }

    public void setEndDateTimestamp(Date endDateTimestamp) {
        this.endDateTimestamp = endDateTimestamp;
    }

    @Override
    public String toString() {
        return "PatientConnection{" +
            "id=" + id +
            ", patientId='" + patientId + '\'' +
            ", startDate=" + startDate +
            ", ecgConsumed=" + ecgConsumed +
            ", ecgLeft=" + ecgLeft +
            ", plan=" + plan +
            ", connectionStatus=" + connectionStatus +
            ", endDate=" + endDate +
            ", patientProfile=" + patientProfile +
            ", status=" + status +
            ", ecgFromPlan=" + ecgFromPlan +
            ", startDateTimestamp=" + startDateTimestamp +
            ", endDateTimestamp=" + endDateTimestamp +
            '}';
    }
}


