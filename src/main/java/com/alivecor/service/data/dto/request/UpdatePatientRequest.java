package com.alivecor.service.data.dto.request;

public class UpdatePatientRequest {

private String mrn;
private String phone;
private String email;
private boolean isEmail;
private boolean isSms;
private int ecgTopup;

    public UpdatePatientRequest(String mrn, String phone, String email, boolean isEmail, boolean isSms, int ecgTopup) {
        this.mrn = mrn;
        this.phone = phone;
        this.email = email;
        this.isEmail = isEmail;
        this.isSms = isSms;
        this.ecgTopup = ecgTopup;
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

