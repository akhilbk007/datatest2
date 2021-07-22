package com.alivecor.data.service;

import com.alivecor.remoteclient.GetClient;
import com.alivecor.data.dto.DeviceInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeviceInfoService {

    @Autowired
    private GetClient getClient;

    /**
     *
     * @param recordingId
     * @return - returns the device serial number
     */
    public DeviceInfoDto getDeviceInfoDto(String recordingId, String apiKey) {

        return getClient.getDeviceInfo(recordingId, apiKey);
    }
}
