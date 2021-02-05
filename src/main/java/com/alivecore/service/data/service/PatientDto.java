package com.alivecore.service.data.service;

public class PatientDto {

    private String id;
    private String mrn;
    private String  dob;
    private String email;
    private String firstName;
    private String lastName;
    private Integer sex;

    public PatientDto() {
    }

    public PatientDto(String id, String mrn, String dob, String email, String firstName, String lastName, Integer sex) {
        this.id = id;
        this.mrn = mrn;
        this.dob = dob;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.sex = sex;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    @Override
    public String toString() {
        return "PatientDto{" +
            "id='" + id + '\'' +
            ", mrn='" + mrn + '\'' +
            ", dob='" + dob + '\'' +
            ", email='" + email + '\'' +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", sex=" + sex +
            '}';
    }
}
