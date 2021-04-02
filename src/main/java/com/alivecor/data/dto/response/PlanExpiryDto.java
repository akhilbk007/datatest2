package com.alivecor.data.dto.response;

import com.alivecor.data.db.model.PatientConnection;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class PlanExpiryDto {
    private String name;
    private String mrn;
    private String phone;
    private String email;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss Z", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date planStartDate;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss Z", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date planEndDate;

    public PlanExpiryDto() {

    }


    public PlanExpiryDto(String name, String mrn, String phone, String email, Date planStartDate, Date planEndDate) {
        this.name = name;
        this.mrn = mrn;
        this.phone = phone;
        this.email = email;
        this.planStartDate = planStartDate;
        this.planEndDate = planEndDate;
    }

    public PlanExpiryDto(PatientConnection patConn) {
        String firstName = patConn.getPatientProfile().getFirstName();
        String lastName = patConn.getPatientProfile().getLastName();
        String patientFullName = firstName + " " + lastName;
        this.name = patientFullName;
        this.mrn = patConn.getPatientProfile().getMrn();
        this.phone = patConn.getPatientProfile().getPhone();
        this.email = patConn.getPatientProfile().getEmail();
        this.planStartDate = patConn.getStartDateTimestamp();
        this.planEndDate = patConn.getEndDateTimestamp();
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Date getPlanStartDate() {
        return planStartDate;
    }

    public void setPlanStartDate(Date planStartDate) {
        this.planStartDate = planStartDate;
    }


    public Date getPlanEndDate() {
        return planEndDate;
    }

    public void setPlanEndDate(Date planEndDate) {
        this.planEndDate = planEndDate;
    }


    @Override
    public String toString() {
        return "PlanExpiryDto{" +
                "name='" + name + '\'' +
                ", uhid='" + mrn + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", planStartDate=" + planStartDate +
                ", planEndDate=" + planEndDate +
                '}';
    }

}
