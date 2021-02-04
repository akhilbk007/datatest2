package com.alivecore.service.data.db.model;

import javax.persistence.*;

@Entity
@Table(name = "alerts_config")
public class AlertsConfig {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "no_ecg_left")
    private int noEcgLeft;

    @Column(name = "no_day_left")
    private int noDayLeft;

    public AlertsConfig() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNoEcgLeft() {
        return noEcgLeft;
    }

    public void setNoEcgLeft(int noEcgLeft) {
        this.noEcgLeft = noEcgLeft;
    }

    public int getNoDayLeft() {
        return noDayLeft;
    }

    public void setNoDayLeft(int noDayLeft) {
        this.noDayLeft = noDayLeft;
    }

    @Override
    public String toString() {
        return "AlertsConfig{" +
            "id=" + id +
            ", noEcgLeft=" + noEcgLeft +
            ", noDayLeft=" + noDayLeft +
            '}';
    }
}
