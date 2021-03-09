package com.alivecor.service.data.dto.request;

import java.sql.Date;

public class AddPlanRequest {

    String mrn;
    String connectionTemplateId;
    Integer ecgAllowed;
    Integer ecgConsumed;
    Integer ecgLeft;
    long startDate;
    long endDate;

    public AddPlanRequest() {
    }

    public AddPlanRequest(String mrn, String connectionTemplateId, Integer ecgAllowed,
                          Integer ecgConsumed, Integer ecgLeft, long startDate,
                          long endDate) {
        this.mrn = mrn;
        this.connectionTemplateId = connectionTemplateId;
        this.ecgAllowed = ecgAllowed;
        this.ecgConsumed = ecgConsumed;
        this.ecgLeft = ecgLeft;
        this.startDate = startDate;
        this.endDate = endDate;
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
}
