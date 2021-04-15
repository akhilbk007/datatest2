package com.alivecor.data.dto.response;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.utils.ExpiryStatus;
import com.alivecor.utils.Utils;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExpiryReportDto {

    private String mrn;
    private String name;
    private Integer age;
    private String phone;
    private String email;

    @JsonFormat(pattern = "dd-MMM-yyyy", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date planStartDate;

    @JsonFormat(pattern = "dd-MMM-yyyy", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date planEndDate;

    private Integer ecgLeft;
    private String planName;
    private Integer duration;
    private Integer maxEcg;
    private ExpiryStatus expiryStatus;
    private String expiryStatusValue;

    public ExpiryReportDto() {
    }

    public ExpiryReportDto(String mrn, String name, Integer age, String phone, String email,
                           Date planStartDate, Date planEndDate, Integer ecgLeft,
                           String planName, Integer duration, Integer maxEcg,
                           ExpiryStatus expiryStatus, String expiryStatusValue) {
        this.mrn = mrn;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.email = email;
        this.planStartDate = planStartDate;
        this.planEndDate = planEndDate;
        this.ecgLeft = ecgLeft;
        this.planName = planName;
        this.duration = duration;
        this.maxEcg = maxEcg;
        this.expiryStatus = expiryStatus;
        this.expiryStatusValue = expiryStatusValue;
    }

    public ExpiryReportDto(PatientConnection patientConnection, Integer noOfEcg, Integer noOfDays) {
        this.mrn = patientConnection.getPatientProfile().getMrn();
        String firstName = patientConnection.getPatientProfile().getFirstName() != null
            ? patientConnection.getPatientProfile().getFirstName() : "";
        String lastName = patientConnection.getPatientProfile().getLastName() != null
            ? patientConnection.getPatientProfile().getLastName() : "";
        this.name = firstName + " " + lastName;
        String dob = patientConnection.getPatientProfile().getDob();
        if (dob != null) {
            try {
                DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                Date dateOfBirth = format.parse(dob);
                age = Utils.getAge(dateOfBirth);
                this.setAge(age);
            } catch (ParseException ex) {
                ex.printStackTrace();
            }
        }
        this.phone = patientConnection.getPatientProfile().getPhone();
        this.email = patientConnection.getPatientProfile().getEmail();
        this.planStartDate = patientConnection.getStartDateTimestamp();
        this.planEndDate = patientConnection.getEndDateTimestamp();
        this.ecgLeft = patientConnection.getEcgLeft();
        this.planName = patientConnection.getPlan().getName();
        this.duration = patientConnection.getPlan().getDuration();
        this.maxEcg = patientConnection.getPlan().getMaxEcg();

        if (planEndDate.before(Utils.getDayStartTime(new Date(), 0)) || ecgLeft <= 0) {
            this.expiryStatus = ExpiryStatus.ALREADY_EXPIRED;
            this.expiryStatusValue = ExpiryStatus.ALREADY_EXPIRED.getValue();
        } else if (Utils.getDayStartTime(new Date(), noOfDays - 1).equals(Utils.getDayStartTime(planEndDate, 0)) ||
            Utils.getDayStartTime(new Date(), noOfDays - 1).after(Utils.getDayStartTime(planEndDate, 0)) ||
            (ecgLeft > 0 && ecgLeft <= noOfEcg)) {
            this.expiryStatus = ExpiryStatus.NEARING_EXPIRY;
            this.expiryStatusValue = ExpiryStatus.NEARING_EXPIRY.getValue();
        } else {
            this.expiryStatus = ExpiryStatus.GOOD_TO_CONTINUE;
            this.expiryStatusValue = ExpiryStatus.GOOD_TO_CONTINUE.getValue();
        }
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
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

    public Integer getEcgLeft() {
        return ecgLeft;
    }

    public void setEcgLeft(Integer ecgLeft) {
        this.ecgLeft = ecgLeft;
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

    public ExpiryStatus getExpiryStatus() {
        return expiryStatus;
    }

    public void setExpiryStatus(ExpiryStatus expiryStatus) {
        this.expiryStatus = expiryStatus;
    }

    public String getExpiryStatusValue() {
        return expiryStatusValue;
    }

    public void setExpiryStatusValue(String expiryStatusValue) {
        this.expiryStatusValue = expiryStatusValue;
    }

    @Override
    public String toString() {
        return "ExpiryReportDto{" +
            "mrn='" + mrn + '\'' +
            ", name='" + name + '\'' +
            ", age=" + age +
            ", phone='" + phone + '\'' +
            ", email='" + email + '\'' +
            ", planStartDate=" + planStartDate +
            ", planEndDate=" + planEndDate +
            ", ecgLeft=" + ecgLeft +
            ", planName='" + planName + '\'' +
            ", duration=" + duration +
            ", maxEcg=" + maxEcg +
            ", expiryStatus=" + expiryStatus +
            ", expiryStatusValue='" + expiryStatusValue + '\'' +
            '}';
    }
}
