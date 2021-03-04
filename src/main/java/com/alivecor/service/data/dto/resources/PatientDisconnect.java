package com.alivecor.service.data.dto.resources;

public class PatientDisconnect {

    public String uhid;
    public PatientAction action;

    public PatientDisconnect()
    {

    }


    public PatientDisconnect(String uhid, PatientAction action) {
        this.uhid = uhid;
        this.action = action;
    }

    public String getUhid() {
        return uhid;
    }

    public void setUhid(String uhid) {
        this.uhid = uhid;
    }

    public PatientAction getAction() {
        return action;
    }



    public void setAction(PatientAction action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "PatientDisconnect{" +
                "uhid='" + uhid + '\'' +
                ", action=" + action +
                '}';
    }


}
