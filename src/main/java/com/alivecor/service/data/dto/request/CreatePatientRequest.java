package com.alivecor.service.data.dto.request;

public class CreatePatientRequest {

    private String mrn;
    private String firstName;
    private String lastName;
    private String dob;
    private Integer sex;
    private String mobile;
    private String email;
    private String password;
    private String connectionTemplateId;
    private Integer ecgAllowed;
    private Integer ecgConsumed;
    private Integer ecgLeft;
    private Long startDate;
    private Long endDate;
    private String countryCode;
    private boolean isSms;
    private boolean isEmail;

    public CreatePatientRequest() {
    }

    public CreatePatientRequest(String mrn, String firstName, String lastName, String dob, Integer sex, String mobile, String email,
                                String password, String connectionTemplateId, Integer ecgAllowed, Integer ecgConsumed, Integer ecgLeft,
                                Long startDate, Long endDate, String countryCode, boolean isSms, boolean isEmail) {
        this.mrn = mrn;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.sex = sex;
        this.mobile = mobile;
        this.email = email;
        this.password = password;
        this.connectionTemplateId = connectionTemplateId;
        this.ecgAllowed = ecgAllowed;
        this.ecgConsumed = ecgConsumed;
        this.ecgLeft = ecgLeft;
        this.startDate = startDate;
        this.endDate = endDate;
        this.countryCode = countryCode;
        this.isSms = isSms;
        this.isEmail = isEmail;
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

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setIsEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConnectionTemplateId() {
        return connectionTemplateId;
    }

    public void setConnectionTemplateId(String connectionTemplateId) {
        this.connectionTemplateId = connectionTemplateId;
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

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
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
}
