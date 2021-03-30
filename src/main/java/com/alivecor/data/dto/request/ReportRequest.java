package com.alivecor.data.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class ReportRequest {

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    Date fromDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    Date toDate;
    String mrn;

    public ReportRequest() {

    }
    public String getMrn() {
        return mrn;
    }

    public void setMrn(String mrn) {
        this.mrn = mrn;
    }

    public ReportRequest(Date fromDate, Date toDate, String mrn) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.mrn = mrn;
    }

    public Date getFromDate() {
        return fromDate;
    }

    public void setFromDate(Date fromDate) {
        this.fromDate = fromDate;
    }

    @Override
    public String toString() {
        return "DateRequest{" +
                "fromDate=" + fromDate +
                ", toDate=" + toDate +
                ", mrn='" + mrn + '\'' +
                '}';
    }

    public Date getToDate() {
        return toDate;
    }


    public void setToDate(Date toDate) {
        this.toDate = toDate;
    }


}
