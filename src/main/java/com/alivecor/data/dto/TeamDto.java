package com.alivecor.data.dto;

public class TeamDto {

    private String id;
    private String name;

    public TeamDto() {
    }

    public TeamDto(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "TeamDto{" +
            "id=" + id +
            ", name='" + name + '\'' +
            '}';
    }
}
