package com.alivecor.data.dto.response;

import com.alivecor.data.db.model.PatientConnection;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class EcgLimitDto {

    private String name;
    private String mrn;
    private String phone;
    private String email;
    private int ecgLeft;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss Z", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date expiryDate;
    private String planName;
    private Integer duration;
    private Integer maxEcg;

    public EcgLimitDto() {

    }

    public EcgLimitDto(PatientConnection patConn) {
        String firstName = patConn.getPatientProfile().getFirstName();
        String lastName = patConn.getPatientProfile().getLastName();
        String patientFullName = firstName + " " + lastName;
        this.name = patientFullName;
        this.mrn = patConn.getPatientProfile().getMrn();
        this.phone = patConn.getPatientProfile().getPhone();
        this.email = patConn.getPatientProfile().getEmail();
        this.expiryDate = patConn.getEndDateTimestamp();
        this.ecgLeft = patConn.getEcgLeft();
        this.ecgLeft = patConn.getEcgLeft();
        this.planName = patConn.getPlan().getName();
        this.duration = patConn.getPlan().getDuration();
        this.maxEcg = patConn.getPlan().getMaxEcg();
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EcgLimitDto(String name, String mrn, String phone, String email, int ecgLeft, Date expiryDate,
                       String planName, Integer duration, Integer maxEcg) {
        this.name = name;
        this.mrn = mrn;
        this.phone = phone;
        this.email = email;
        this.ecgLeft = ecgLeft;
        this.expiryDate = expiryDate;
        this.planName = planName;
        this.duration = duration;
        this.maxEcg = maxEcg;
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getEcgLeft() {
        return ecgLeft;
    }

    public void setEcgLeft(int ecgLeft) {
        this.ecgLeft = ecgLeft;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getMaxEcg() {
        return maxEcg;
    }

    public void setMaxEcg(Integer maxEcg) {
        this.maxEcg = maxEcg;
    }

    @Override
    public String toString() {
        return "EcgLimitDto{" +
            "name='" + name + '\'' +
            ", mrn='" + mrn + '\'' +
            ", phone='" + phone + '\'' +
            ", email='" + email + '\'' +
            ", ecgLeft=" + ecgLeft +
            ", expiryDate=" + expiryDate +
            ", planName='" + planName + '\'' +
            ", duration=" + duration +
            ", maxEcg=" + maxEcg +
            '}';
    }
}
