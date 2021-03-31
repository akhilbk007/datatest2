package com.alivecor.data.dto;

public class InterpretationDto {

    private String value;
    private Boolean enabled;
    private Integer quickInterpretationId;

    public InterpretationDto()
    {

    }

    public InterpretationDto(String value, Boolean enabled, Integer quickInterpretationId) {
        this.value = value;
        this.enabled = enabled;
        this.quickInterpretationId = quickInterpretationId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getQuickInterpretationId() {
        return quickInterpretationId;
    }

    @Override
    public String toString() {
        return "InterpretationDto{" +
                "value='" + value + '\'' +
                ", enabled=" + enabled +
                ", quickInterpretationId=" + quickInterpretationId +
                '}';
    }

    public void setQuickInterpretationId(Integer quickInterpretationId) {
        this.quickInterpretationId = quickInterpretationId;
    }


}
