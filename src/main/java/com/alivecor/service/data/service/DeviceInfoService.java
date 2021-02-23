package com.alivecor.service.data.service;

import com.alivecor.service.data.dto.DeviceInfoDto;
import com.alivecor.service.remoteclient.GetClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeviceInfoService {

    @Autowired
    private GetClient getClient;

    public DeviceInfoDto getDeviceInfoDto(String recordingId) {

        return getClient.getDeviceInfo(recordingId);
    }
}
