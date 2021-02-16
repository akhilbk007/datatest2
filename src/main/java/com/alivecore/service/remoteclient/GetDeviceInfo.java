package com.alivecore.service.remoteclient;

import com.alivecore.service.data.dto.DeviceInfoDto;
import com.alivecore.service.data.dto.PatientDto;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;

@Component
public class GetDeviceInfo {

    private final Logger logger = LoggerFactory.getLogger(GetDeviceInfo.class);

    @Value("${alivecor.http.socketTimeOut:6000}")
    private Integer socketTimeOut;
    @Value("${alivecor.http.connectionTimeOut:7000}")
    private Integer connectionTimeOut;
    @Value("${alivecor.apikey}")
    private String apiKey;
    @Value("${alivecor.fetch.url}")
    private String url;

    Type type = new TypeToken<DeviceInfoDto>() {
    }.getType();

    public String getData(String uri) {

    }

}
