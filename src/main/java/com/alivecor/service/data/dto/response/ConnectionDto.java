package com.alivecor.service.data.dto.response;

public class ConnectionDto {

    private String connectionTemplateId;
    private Integer maxEcg;
    private Integer duration;
    private String name ;

    public ConnectionDto()
    {

    }
    public ConnectionDto(String connectionTemplateId, Integer maxEcg, Integer duration, String name) {
        this.connectionTemplateId = connectionTemplateId;
        this.maxEcg = maxEcg;
        this.duration = duration;
        this.name = name;
    }

    public String getConnectionTemplateId() {
        return connectionTemplateId;
    }

    public void setConnectionTemplateId(String connectionTemplateId) {
        this.connectionTemplateId = connectionTemplateId;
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

    @Override
    public String toString() {
        return "ConnectionDto{" +
                "connectionCode='" + connectionTemplateId + '\'' +
                ", maxEcg=" + maxEcg +
                ", duration=" + duration +
                ", name='" + name + '\'' +
                '}';
    }
}
