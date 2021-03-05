package com.alivecor.service.data.dto.request;

import com.alivecor.service.util.definition.KproPatient;


public class DisconnectPatient {

    private String uhid;
    private KproPatient action;

    public DisconnectPatient(String uhid, KproPatient action) {
        this.uhid = uhid;
        this.action = action;
    }

    public String getUhid() {
        return uhid;
    }

    public void setUhid(String uhid) {
        this.uhid = uhid;
    }

    public KproPatient getAction() {
        return action;
    }

    public void setAction(KproPatient action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "DisconnectPatient{" +
                "uhid='" + uhid + '\'' +
                ", action=" + action +
                '}';
    }
}
