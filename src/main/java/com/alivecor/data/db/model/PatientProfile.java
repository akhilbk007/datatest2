package com.alivecor.data.db.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "patient_profile")
public class PatientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientId;
    private String mrn;
    private String dob;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private Integer sex;
    private boolean isSms;
    private boolean isEmail;

    @ManyToOne
    private Practice practice;

    public PatientProfile() {
    }

    public PatientProfile(Long id, String patientId, String mrn, String dob, String email,
                          String phone, String firstName, String lastName, Integer sex,
                          boolean isSms, boolean isEmail, Practice practice) {
        this.id = id;
        this.patientId = patientId;
        this.mrn = mrn;
        this.dob = dob;
        this.email = email;
        this.phone = phone;
        this.firstName = firstName;
        this.lastName = lastName;
        this.sex = sex;
        this.isSms = isSms;
        this.isEmail = isEmail;
        this.practice = practice;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public boolean getIsSms() {
        return isSms;
    }

    public void setIsSms(boolean sms) {
        isSms = sms;
    }

    public boolean getIsEmail() {
        return isEmail;
    }

    public void setIsEmail(boolean email) {
        isEmail = email;
    }

    public Practice getPractice() {
        return practice;
    }

    public void setPractice(Practice practice) {
        this.practice = practice;
    }

    @Override
    public String toString() {
        return "PatientProfile{" +
            "id=" + id +
            ", patientId='" + patientId + '\'' +
            ", mrn='" + mrn + '\'' +
            ", dob='" + dob + '\'' +
            ", email='" + email + '\'' +
            ", phone='" + phone + '\'' +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", sex=" + sex +
            ", isSms=" + isSms +
            ", isEmail=" + isEmail +
            ", practice=" + practice +
            '}';
    }
}
