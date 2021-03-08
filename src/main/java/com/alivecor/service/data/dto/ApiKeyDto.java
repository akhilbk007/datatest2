package com.alivecor.service.data.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ApiKeyDto {
    @SerializedName("apiKey")
    @Expose
    String apiKey;

    public ApiKeyDto() {
    }

    public ApiKeyDto(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String toString() {
        return "ApiKeyDto{" +
            "apiKey='" + apiKey + '\'' +
            '}';
    }
}