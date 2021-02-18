package com.alivecore.service.data.service;

import com.alivecore.service.data.dto.DeviceInfoDto;
import com.alivecore.service.remoteclient.GetClient;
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
