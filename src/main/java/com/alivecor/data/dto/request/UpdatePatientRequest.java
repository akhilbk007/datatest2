package com.alivecor.data.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class UpdatePatientRequest {

    private String mrn;
    private String phone;
    private String email;
    private boolean isEmail;
    private boolean isSms;
    private int ecgTopup;
    private String connectionId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endDate;

    public UpdatePatientRequest(String mrn, String phone, String email, boolean isEmail, boolean isSms, int ecgTopup,
                                String connectionId, Date startDate, Date endDate) {
        this.mrn = mrn;
        this.phone = phone;
        this.email = email;
        this.isEmail = isEmail;
        this.isSms = isSms;
        this.ecgTopup = ecgTopup;
        this.connectionId = connectionId;
        this.startDate = startDate;
        this.endDate = endDate;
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

    public boolean isEmail() {
        return isEmail;
    }

    public void setEmail(boolean email) {
        isEmail = email;
    }

    public boolean isSms() {
        return isSms;
    }

    public void setSms(boolean sms) {
        isSms = sms;
    }

    public int getEcgTopup() {
        return ecgTopup;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public void setEcgTopup(int ecgTopup) {
        this.ecgTopup = ecgTopup;
    }

    @Override
    public String toString() {
        return "PatientRequest{" +
                "mrn='" + mrn + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", isEmail=" + isEmail +
                ", isSms=" + isSms +
                ", ecgTopup=" + ecgTopup +
                '}';
    }

}

