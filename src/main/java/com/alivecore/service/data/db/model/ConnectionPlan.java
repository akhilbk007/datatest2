package com.alivecore.service.data.db.model;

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

    @Column(name = "max_days")
    private Integer maxDays;

    @Column(name = "description")
    private String description;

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

    public Integer getMaxDays() {
        return maxDays;
    }

    public void setMaxDays(Integer maxDays) {
        this.maxDays = maxDays;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "ConnectionPlan{" +
            "id=" + id +
            ", connectionCode='" + connectionCode + '\'' +
            ", maxEcg='" + maxEcg + '\'' +
            ", maxDays='" + maxDays + '\'' +
            ", description='" + description + '\'' +
            '}';
    }
}

