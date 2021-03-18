package com.alivecor.data.dto.resource;

import java.util.Date;

public class OverlappingPlanResource {

    private Date startDateTimestamp;
    private  Date endDateTimestamp;

    public OverlappingPlanResource()
    {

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
