package com.alivecor.data.dto;

public class TeamDto {

    private String teamID;
    private String teamName;

    public TeamDto() {
    }

    public TeamDto(String teamID, String teamName) {
        this.teamID = teamID;
        this.teamName = teamName;
    }

    public String getTeamID() {
        return teamID;
    }

    public void setTeamID(String teamID) {
        this.teamID = teamID;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    @Override
    public String toString() {
        return "TeamDto{" +
            "id=" + teamID +
            ", name='" + teamName + '\'' +
            '}';
    }
}
