package com.alivecor.data.dto.response;

import java.sql.Timestamp;

public class EcgDto {

 private int serialNumber;
 private String patientName;
 private String uhid;
 private int age;
 private String phoneNumber;
 private String deviceId;
 private String plan ;
 private String Interpretation;
 private Timestamp ecgTaken;
 private Timestamp ecgResponse;
 private Timestamp totalResponseTime;


 public EcgDto()
 {

 }

    public EcgDto(int serialNumber, String patientName, String uhid, int age, String phoneNumber, String deviceId,
                  String plan, String interpretation, Timestamp ecgTaken, Timestamp ecgResponse, Timestamp totalResponseTime) {
        this.serialNumber = serialNumber;
        this.patientName = patientName;
        this.uhid = uhid;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.deviceId = deviceId;
        this.plan = plan;
        Interpretation = interpretation;
        this.ecgTaken = ecgTaken;
        this.ecgResponse = ecgResponse;
        this.totalResponseTime = totalResponseTime;
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(int serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getUhid() {
        return uhid;
    }

    public void setUhid(String uhid) {
        this.uhid = uhid;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getInterpretation() {
        return Interpretation;
    }

    public void setInterpretation(String interpretation) {
        Interpretation = interpretation;
    }

    public Timestamp getEcgTaken() {
        return ecgTaken;
    }

    public void setEcgTaken(Timestamp ecgTaken) {
        this.ecgTaken = ecgTaken;
    }

    public Timestamp getEcgResponse() {
        return ecgResponse;
    }

    public void setEcgResponse(Timestamp ecgResponse) {
        this.ecgResponse = ecgResponse;
    }

    public Timestamp getTotalResponseTime() {
        return totalResponseTime;
    }

    public void setTotalResponseTime(Timestamp totalResponseTime) {
        this.totalResponseTime = totalResponseTime;
    }

    @Override
    public String toString() {
        return "EcgDto{" +
                "serialNumber=" + serialNumber +
                ", patientName='" + patientName + '\'' +
                ", uhid='" + uhid + '\'' +
                ", age=" + age +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", plan='" + plan + '\'' +
                ", Interpretation='" + Interpretation + '\'' +
                ", ecgTaken=" + ecgTaken +
                ", ecgResponse=" + ecgResponse +
                ", totalResponseTime=" + totalResponseTime +
                '}';
    }
}
