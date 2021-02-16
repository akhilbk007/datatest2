package com.alivecore.service.data.dto;

public class DeviceInfoDto {

    String hardwareType;
    String hardwareRevision;
    String firmwareRevision;
    String serialNumber;

    public DeviceInfoDto() {

    }

    public DeviceInfoDto(String hardwareType, String hardwareRevision,
                         String firmwareRevision, String serialNumber) {
        this.hardwareType = hardwareType;
        this.hardwareRevision = hardwareRevision;
        this.firmwareRevision = firmwareRevision;
        this.serialNumber = serialNumber;
    }

    public String getHardwareType() {
        return hardwareType;
    }

    public void setHardwareType(String hardwareType) {
        this.hardwareType = hardwareType;
    }

    public String getHardwareRevision() {
        return hardwareRevision;
    }

    public void setHardwareRevision(String hardwareRevision) {
        this.hardwareRevision = hardwareRevision;
    }

    public String getFirmwareRevision() {
        return firmwareRevision;
    }

    public void setFirmwareRevision(String firmwareRevision) {
        this.firmwareRevision = firmwareRevision;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
}
