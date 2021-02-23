package com.alivecore.service.data.db.dto;

import com.alivecore.service.data.dto.DeviceInfoDto;

public class Ecg {

    private String id;
    private String patientId;
    private int duration;
    private int heartRate;
    private String note;
    private String algorithmDetermination;
    private Object data;
    private String recordedAt;
    private DeviceInfoDto deviceInfo;

    @Override
    public String toString() {
        return "Ecg{" +
            "id='" + id + '\'' +
            ", patientId='" + patientId + '\'' +
            ", duration=" + duration +
            ", heartRate=" + heartRate +
            ", note='" + note + '\'' +
            ", algorithmDetermination='" + algorithmDetermination + '\'' +
            ", data=" + data +
            ", recordedAt='" + recordedAt + '\'' +
            ", deviceInfoDto=" + deviceInfo +
            '}';
    }

    public DeviceInfoDto getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfoDto deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getAlgorithmDetermination() {
        return algorithmDetermination;
    }

    public void setAlgorithmDetermination(String algorithmDetermination) {
        this.algorithmDetermination = algorithmDetermination;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(String recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
