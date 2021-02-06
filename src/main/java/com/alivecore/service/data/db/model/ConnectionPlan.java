package com.alivecore.service.data.db.model;

import javax.persistence.*;

@Entity
@Table(name = "connection_plan")
public class ConnectionPlan {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "connection_code")
    private String connectionCode;

    @Column(name = "max_ecg")
    private String maxEcg;

    @Column(name = "max_days")
    private String maxDays;

    @Column(name = "description")
    private String description;

    public ConnectionPlan() {
    }

    public ConnectionPlan(Long id, String connectionCode, String maxEcg, String maxDays, String description) {
        this.id = id;
        this.connectionCode = connectionCode;
        this.maxEcg = maxEcg;
        this.maxDays = maxDays;
        this.description = description;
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

    public String getMaxEcg() {
        return maxEcg;
    }

    public void setMaxEcg(String maxEcg) {
        this.maxEcg = maxEcg;
    }

    public String getMaxDays() {
        return maxDays;
    }

    public void setMaxDays(String maxDays) {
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

