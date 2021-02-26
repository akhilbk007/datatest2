package com.alivecor.service.data.dto.resource;

import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientTopup;

public class PatientResource {

    private String mrn;
    private String firstName;
    private String lastName;
    private String dob;
    private Integer sex;
    private String phone;
    private String email;
    private String connectionCode;
    private Integer ecgAllowed;   //Max ecg of plan + Topup
    private Integer ecgConsumed;
    private Integer ecgLeft;
    private Long startDate;
    private Long endDate;
    private boolean isSms;
    private boolean isEmail;
    private boolean isActive;
    private Integer ecgTopup;

    public PatientResource() {
    }

    public PatientResource(String mrn, String firstName, String lastName, String dob,
                           Integer sex, String phone, String email, String connectionCode,
                           Integer ecgAllowed, Integer ecgConsumed, Integer ecgLeft,
                           Long startDate, Long endDate, boolean isSms, boolean isEmail,
                           boolean isActive, Integer ecgTopup) {
        this.mrn = mrn;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.sex = sex;
        this.phone = phone;
        this.email = email;
        this.connectionCode = connectionCode;
        this.ecgAllowed = ecgAllowed;
        this.ecgConsumed = ecgConsumed;
        this.ecgLeft = ecgLeft;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isSms = isSms;
        this.isEmail = isEmail;
        this.isActive = isActive;
        this.ecgTopup = ecgTopup;
    }

    public PatientResource(Long id, PatientConnection patientConnection,
                           PatientTopup patientTopup) {
        this.mrn = patientConnection.getPatientProfile().getMrn();
        this.firstName = patientConnection.getPatientProfile().getFirstName();
        this.lastName = patientConnection.getPatientProfile().getLastName();
        this.dob = patientConnection.getPatientProfile().getDob();
        this.sex = patientConnection.getPatientProfile().getSex();
        this.phone = patientConnection.getPatientProfile().getPhone();
        this.email = patientConnection.getPatientProfile().getEmail();
        this.connectionCode = patientConnection.getPlan().getConnectionCode();
        if (patientTopup != null) {
            this.ecgAllowed = patientConnection.getEcgFromPlan() + patientTopup.getEcgTopup();
        } else {
            this.ecgAllowed = patientConnection.getEcgFromPlan();
        }
        this.ecgConsumed = patientConnection.getEcgConsumed();
        this.ecgLeft = patientConnection.getEcgLeft();
        this.startDate = patientConnection.getStartDate();
        this.endDate = patientConnection.getEndDate();
        this.isEmail = patientConnection.getPatientProfile().isEmail();
        this.isSms = patientConnection.getPatientProfile().isSms();
        if (patientTopup != null) {
            this.ecgTopup = patientTopup.getEcgTopup();
        }
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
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

    public String getConnectionCode() {
        return connectionCode;
    }

    public void setConnectionCode(String connectionCode) {
        this.connectionCode = connectionCode;
    }

    public Integer getEcgAllowed() {
        return ecgAllowed;
    }

    public void setEcgAllowed(Integer ecgAllowed) {
        this.ecgAllowed = ecgAllowed;
    }

    public Integer getEcgConsumed() {
        return ecgConsumed;
    }

    public void setEcgConsumed(Integer ecgConsumed) {
        this.ecgConsumed = ecgConsumed;
    }

    public Integer getEcgLeft() {
        return ecgLeft;
    }

    public void setEcgLeft(Integer ecgLeft) {
        this.ecgLeft = ecgLeft;
    }

    public Long getStartDate() {
        return startDate;
    }

    public void setStartDate(Long startDate) {
        this.startDate = startDate;
    }

    public Long getEndDate() {
        return endDate;
    }

    public void setEndDate(Long endDate) {
        this.endDate = endDate;
    }

    public boolean isSms() {
        return isSms;
    }

    public void setSms(boolean sms) {
        isSms = sms;
    }

    public boolean isEmail() {
        return isEmail;
    }

    public void setEmail(boolean email) {
        isEmail = email;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Integer getEcgTopup() {
        return ecgTopup;
    }

    public void setEcgTopup(Integer ecgTopup) {
        this.ecgTopup = ecgTopup;
    }
}

