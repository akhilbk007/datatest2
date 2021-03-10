package com.alivecor.data.dto.resource;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientTopupHistory;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class PatientResource {

    private String mrn;
    private String firstName;
    private String lastName;
    private String dob;
    private Integer sex;
    private String phone;
    private String email;
    private String connectionTemplateId;
    private Integer ecgAllowed;
    private Integer ecgConsumed;
    private Integer ecgLeft;
    private long startDate;
    private long endDate;
    private boolean isSms;
    private boolean isEmail;
    private boolean connectionStatus;
    private Integer ecgTopup;
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDateTimestamp;

    @Temporal(TemporalType.TIMESTAMP)
    private Date endDateTimestamp;

    public PatientResource() {
    }

    public PatientResource(String mrn, String firstName, String lastName, String dob, Integer sex, String phone, String email,
                           String connectionTemplateId, Integer ecgAllowed, Integer ecgConsumed, Integer ecgLeft, long startDate,
                           long endDate, boolean isSms, boolean isEmail, boolean connectionStatus, Integer ecgTopup,
                           Date startDateTimestamp, Date endDateTimestamp) {
        this.mrn = mrn;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.sex = sex;
        this.phone = phone;
        this.email = email;
        this.connectionTemplateId = connectionTemplateId;
        this.ecgAllowed = ecgAllowed;
        this.ecgConsumed = ecgConsumed;
        this.ecgLeft = ecgLeft;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isSms = isSms;
        this.isEmail = isEmail;
        this.connectionStatus = connectionStatus;
        this.ecgTopup = ecgTopup;
        this.startDateTimestamp = startDateTimestamp;
        this.endDateTimestamp = endDateTimestamp;
    }

    public PatientResource(PatientConnection patientConnection,
                           PatientTopupHistory patientTopupHistory) {
        this.mrn = patientConnection.getPatientProfile().getMrn();
        this.firstName = patientConnection.getPatientProfile().getFirstName();
        this.lastName = patientConnection.getPatientProfile().getLastName();
        this.dob = patientConnection.getPatientProfile().getDob();
        this.sex = patientConnection.getPatientProfile().getSex();
        this.phone = patientConnection.getPatientProfile().getPhone();
        this.email = patientConnection.getPatientProfile().getEmail();
        this.connectionTemplateId = patientConnection.getPlan().getConnectionCode();
        if (patientTopupHistory != null) {
            this.ecgAllowed = patientConnection.getEcgFromPlan() + patientTopupHistory.getEcgTopup();
        } else {
            this.ecgAllowed = patientConnection.getEcgFromPlan();
        }
        this.ecgConsumed = patientConnection.getEcgConsumed();
        this.ecgLeft = patientConnection.getEcgLeft();
        this.startDate = patientConnection.getStartDate();
        this.endDate = patientConnection.getEndDate();
        this.isEmail = patientConnection.getPatientProfile().getIsEmail();
        this.isSms = patientConnection.getPatientProfile().getIsSms();
        if (patientTopupHistory != null) {
            this.ecgTopup = patientTopupHistory.getEcgTopup();
        }
        this.connectionStatus = patientConnection.getConnectionStatus();
        this.startDateTimestamp = patientConnection.getStartDateTimestamp();
        this.endDateTimestamp = patientConnection.getEndDateTimestamp();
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

    public void setIsEmail(String email) {
        this.email = email;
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

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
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

    public boolean getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(boolean connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public Integer getEcgTopup() {
        return ecgTopup;
    }

    public void setEcgTopup(Integer ecgTopup) {
        this.ecgTopup = ecgTopup;
    }

    public Date getStartDateTimestamp() {
        return startDateTimestamp;
    }

    public void setStartDateTimestamp(Date startDateTimestamp) {
        this.startDateTimestamp = startDateTimestamp;
    }

    public Date getEndDateTimestamp() {
        return endDateTimestamp;
    }

    public void setEndDateTimestamp(Date endDateTimestamp) {
        this.endDateTimestamp = endDateTimestamp;
    }

    @Override
    public String toString() {
        return "PatientResource{" +
            "mrn='" + mrn + '\'' +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", dob='" + dob + '\'' +
            ", sex=" + sex +
            ", phone='" + phone + '\'' +
            ", email='" + email + '\'' +
            ", connectionTemplateId='" + connectionTemplateId + '\'' +
            ", ecgAllowed=" + ecgAllowed +
            ", ecgConsumed=" + ecgConsumed +
            ", ecgLeft=" + ecgLeft +
            ", startDate=" + startDate +
            ", endDate=" + endDate +
            ", isSms=" + isSms +
            ", isEmail=" + isEmail +
            ", connectionStatus=" + connectionStatus +
            ", ecgTopup=" + ecgTopup +
            ", startDateTimestamp=" + startDateTimestamp +
            ", endDateTimestamp=" + endDateTimestamp +
            '}';
    }
}

