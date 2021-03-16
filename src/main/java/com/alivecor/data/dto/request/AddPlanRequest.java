package com.alivecor.data.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class AddPlanRequest {

    private String mrn;
    private String connectionTemplateId;
    private Integer ecgAllowed;
    private Integer ecgConsumed;
    private Integer ecgLeft;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDateTimestamp;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endDateTimestamp;

    public AddPlanRequest() {
    }

    public AddPlanRequest(String mrn, String connectionTemplateId, Integer ecgAllowed, Integer ecgConsumed, Integer ecgLeft,
                          Date startDateTimestamp, Date endDateTimestamp) {
        this.mrn = mrn;
        this.connectionTemplateId = connectionTemplateId;
        this.ecgAllowed = ecgAllowed;
        this.ecgConsumed = ecgConsumed;
        this.ecgLeft = ecgLeft;
        this.startDateTimestamp = startDateTimestamp;
        this.endDateTimestamp = endDateTimestamp;
    }

    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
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
}
