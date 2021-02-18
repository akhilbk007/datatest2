package com.alivecore.service.data.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PatientDto {
//    {
//        "id":"SMsrMjIsfXG5BAjWYgyMc90vlqfzlcvk", "mrn":"test1234", "dob":"2000-01-01T00:00:00Z",
//        "email":"gimmi@gmail.com", "firstname":"Gimmi", "lastname":"Singh", "sex":2, "phone":"+12349898044"
//    }

    @SerializedName("id")
    @Expose
    private String patientId;

    @SerializedName("mrn")
    @Expose
    private String mrn;

    @SerializedName("dob")
    @Expose
    private String dob;

    @SerializedName("email")
    @Expose
    private String email;

    @SerializedName("firstname")
    @Expose
    private String firstName;

    @SerializedName("lastname")
    @Expose
    private String lastName;

    @SerializedName("sex")
    @Expose
    private int sex;

    @SerializedName("phone")
    @Expose
    private String mobileNo;

    @SerializedName("connectionTemplateId")
    @Expose
    private String planId;

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public PatientDto() {
    }

    public PatientDto(String id, String mrn, String dob, String email, String firstName, String lastName, int sex,
                      String mobileNo, String planId) {
        this.patientId = id;
        this.mrn = mrn;
        this.dob = dob;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.sex = sex;
        this.mobileNo = mobileNo;
        this.planId = planId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public int getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    @Override
    public String toString() {
        return "PatientDto{" +
            "patientId='" + patientId + '\'' +
            ", mrn='" + mrn + '\'' +
            ", dob='" + dob + '\'' +
            ", email='" + email + '\'' +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", sex=" + sex +
            ", mobileNo='" + mobileNo + '\'' +
            ", planId='" + planId + '\'' +
            '}';
    }
}
