package com.alivecor.data.db.model;

import javax.persistence.*;

@Entity
@Table(name = "topup_plan")
public class TopupPlan {

    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "max_ecg")
    private Integer maxEcg;

    @Column(name = "validity")
    private Integer validity;

    @Column(name = "name")
    private String name;

    @Column(name = "is_active")
    private boolean isActive;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMaxEcg() {
        return maxEcg;
    }

    public void setMaxEcg(Integer maxEcg) {
        this.maxEcg = maxEcg;
    }

    public Integer getValidity() {
        return validity;
    }

    public void setValidity(Integer validity) {
        this.validity = validity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return "TopupPlan{" +
                "id=" + id +
                ", maxEcg=" + maxEcg +
                ", duration=" + validity +
                ", name='" + name + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}
