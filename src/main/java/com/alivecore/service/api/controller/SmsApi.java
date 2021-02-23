package com.alivecore.service.api.controller;

import com.alivecore.service.data.dto.DeviceInfoDto;
import com.alivecore.service.data.dto.PatientDto;
import com.alivecore.service.data.service.SmsService;
import com.alivecore.service.remoteclient.GetClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/sms")
public class SmsApi {

    private static final Logger logger = LoggerFactory.getLogger(SmsApi.class);

    @Autowired
    private SmsService smsService;
    @Autowired
    private GetClient getClient;

    @GetMapping(value = "/")
    public void sendSms() throws IOException {

        logger.info("Before");
//        smsService.sendSMS();
        smsService.testMethod();
        logger.info("After");
    }

    @GetMapping(value = "/patient/{patientId}")
    public PatientDto getPatient(@PathVariable("patientId") String patientId
    ) throws IOException {

        logger.info("Before");
//        smsService.sendSMS();
        PatientDto patient = getClient.getPatient(patientId);
        logger.info("After : {}", patient.toString());
        return patient;
    }

    @GetMapping(value = "/recordings/{recordingId}")
    public void getDeviceInfo(@PathVariable("recordingId") String recordingId) {
        DeviceInfoDto deviceInfoDto = getClient.getDeviceInfo(recordingId);
        logger.info("Device info object : {}", deviceInfoDto.toString());
        logger.info(deviceInfoDto.getSerialNumber());
    }
}
