package com.alivecor.data.db.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "interpretation_event")
public class InterpretationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String interpretationValue;
    private String shortValue;
    private Long interpretationId;

    public InterpretationEvent() {
    }

    public InterpretationEvent(Long id, String code, String interpretationValue, String shortValue, Long interpretationId) {
        this.id = id;
        this.code = code;
        this.interpretationValue = interpretationValue;
        this.shortValue = shortValue;
        this.interpretationId = interpretationId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getInterpretationValue() {
        return interpretationValue;
    }

    public void setInterpretationValue(String interpretationValue) {
        this.interpretationValue = interpretationValue;
    }

    public String getShortValue() {
        return shortValue;
    }

    public void setShortValue(String shortValue) {
        this.shortValue = shortValue;
    }

    public Long getInterpretationId() {
        return interpretationId;
    }

    public void setInterpretationId(Long interpretationId) {
        this.interpretationId = interpretationId;
    }

    @Override
    public String toString() {
        return "InterpretationEvent{" +
            "id=" + id +
            ", code='" + code + '\'' +
            ", value='" + interpretationValue + '\'' +
            ", shortValue='" + shortValue + '\'' +
            ", interpretationId=" + interpretationId +
            '}';
    }
}
