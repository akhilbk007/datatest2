package com.alivecore.service.data.db.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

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

    @Column(name = "is_active")
    boolean isActive;

    @Column(name = "end_date")
    private long endDate;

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
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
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
                ", isActive=" + isActive +
                ", endDate=" + endDate +
                '}';
    }
}


