package com.alivecor.service.data.db.model;

import com.alivecor.service.util.definition.PlanStatus;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "connection_plan")
public class ConnectionPlan {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "connection_code")
    private String connectionCode;

    @Column(name = "max_ecg")
    private Integer maxEcg;

    @Column(name = "duration")
    private Integer duration;

    @Column(name = "name")
    private String name;

    @Column(name = "connection_status")
    private boolean connectionStatus;

    @Column(name = "status")
    private PlanStatus status;

    @Column(name = "ecg_from_plan")
    private Integer ecgFromPlan;

    @Override
    public String toString() {
        return "ConnectionPlan{" +
            "id=" + id +
            ", connectionCode='" + connectionCode + '\'' +
            ", maxEcg=" + maxEcg +
            ", duration=" + duration +
            ", name='" + name + '\'' +
            ", connectionStatus=" + connectionStatus +
            ", status=" + status +
            ", ecgFromPlan=" + ecgFromPlan +
            '}';
    }

    public PlanStatus getStatus() {
        return status;
    }

    public void setStatus(PlanStatus status) {
        this.status = status;
    }

    public Integer getEcgFromPlan() {
        return ecgFromPlan;
    }

    public void setEcgFromPlan(Integer ecgFromPlan) {
        this.ecgFromPlan = ecgFromPlan;
    }

    public ConnectionPlan() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConnectionCode() {
        return connectionCode;
    }

    public void setConnectionCode(String connectionCode) {
        this.connectionCode = connectionCode;
    }

    public Integer getMaxEcg() {
        return maxEcg;
    }

    public void setMaxEcg(Integer maxEcg) {
        this.maxEcg = maxEcg;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(boolean connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

}

