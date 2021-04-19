package com.alivecor.data.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class EcgReportDto {

    private String patientName;
    private String mrn;
    private Integer age;
    private String phone;
    private String plan;

    @JsonFormat(pattern = "dd-MMM-yyyy", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.DATE)
    private Date ecgTakenDate;

    @JsonFormat(pattern = "HH:mm", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIME)
    private Date ecgTakenTime;

    private String deviceSerialNo;
    private String interpretation;

    @JsonFormat(pattern = "dd-MMM-yyyy", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date respondedDate;

    @JsonFormat(pattern = "HH:mm", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIME)
    private Date respondedTime;


    public EcgReportDto() {

    }

    public EcgReportDto(String patientName, String mrn, Integer age, String phone,
                        String plan, Date ecgTakenDate, Date ecgTakenTime,
                        String deviceSerialNo, String interpretation, Date respondedDate,
                        Date respondedTime) {
        this.patientName = patientName;
        this.mrn = mrn;
        this.age = age;
        this.phone = phone;
        this.plan = plan;
        this.ecgTakenDate = ecgTakenDate;
        this.ecgTakenTime = ecgTakenTime;
        this.deviceSerialNo = deviceSerialNo;
        this.interpretation = interpretation;
        this.respondedDate = respondedDate;
        this.respondedTime = respondedTime;
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public Integer getAge() {
        return age;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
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

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public Date getEcgTakenDate() {
        return ecgTakenDate;
    }

    public void setEcgTakenDate(Date ecgTakenDate) {
        this.ecgTakenDate = ecgTakenDate;
    }

    public String getDeviceSerialNo() {
        return deviceSerialNo;
    }

    public void setDeviceSerialNo(String deviceSerialNo) {
        this.deviceSerialNo = deviceSerialNo;
    }

    public String getInterpretation() {
        return interpretation;
    }

    public void setInterpretation(String interpretation) {
        this.interpretation = interpretation;
    }

    public Date getRespondedDate() {
        return respondedDate;
    }

    public void setRespondedDate(Date respondedDate) {
        this.respondedDate = respondedDate;
    }

    public Date getEcgTakenTime() {
        return ecgTakenTime;
    }

    public void setEcgTakenTime(Date ecgTakenTime) {
        this.ecgTakenTime = ecgTakenTime;
    }

    public Date getRespondedTime() {
        return respondedTime;
    }

    public void setRespondedTime(Date respondedTime) {
        this.respondedTime = respondedTime;
    }

    @Override
    public String toString() {
        return "EcgReportDto{" +
            "patientName='" + patientName + '\'' +
            ", mrn='" + mrn + '\'' +
            ", age=" + age +
            ", phone='" + phone + '\'' +
            ", plan='" + plan + '\'' +
            ", ecgTakenDate=" + ecgTakenDate +
            ", ecgTakenTime=" + ecgTakenTime +
            ", deviceSerialNo='" + deviceSerialNo + '\'' +
            ", interpretation='" + interpretation + '\'' +
            ", respondedDate=" + respondedDate +
            ", respondedTime=" + respondedTime +
            '}';
    }
}
