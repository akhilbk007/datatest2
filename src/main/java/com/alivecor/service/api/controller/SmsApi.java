package com.alivecor.service.api.controller;

import com.alivecor.service.data.dto.DeviceInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.data.service.SmsService;
import com.alivecor.service.remoteclient.GetClient;
import com.alivecor.service.remoteclient.PostClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
    @Autowired
    private PostClient postClient;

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

   /* @PostMapping(value = "/patient")
    public void createPatientInKardia() {
        postClient.createKardiaPatient();
    }
*/
//    @PostMapping(value = "/mobile-user")
//    public void createKardiaMobileUser() {
//        postClient.createKardiaMobileUser();
//    }
}
