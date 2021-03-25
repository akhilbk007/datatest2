package com.alivecor.data.dto.resource;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

public class OverlappingPlanResource {

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date startDateTimestamp;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Kolkata")
    @Temporal(TemporalType.TIMESTAMP)
    private Date endDateTimestamp;

    public OverlappingPlanResource() {

    }

    public OverlappingPlanResource(Date startDateTimestamp, Date endDateTimestamp) {
        this.startDateTimestamp = startDateTimestamp;
        this.endDateTimestamp = endDateTimestamp;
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

    @Override
    public String toString() {
        return "OverlappingPlanResource{" +
            "startDateTimestamp=" + startDateTimestamp +
            ", endDateTimestamp=" + endDateTimestamp +
            '}';
    }
}
