/**
 * This is class is used for testing purpose
 */
package com.alivecor.api.controller;

import com.alivecor.data.dto.DeviceInfoDto;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.data.service.EcgHistoryService;
import com.alivecor.data.service.PatientService;
import com.alivecor.data.service.SmsService;
import com.alivecor.remoteclient.GetClient;
import com.alivecor.remoteclient.PostClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/test")
public class TestApi {

    private static final Logger logger = LoggerFactory.getLogger(TestApi.class);

    @Autowired
    private SmsService smsService;
    @Autowired
    private GetClient getClient;
    @Autowired
    private PostClient postClient;
    @Autowired
    private PatientService patientService;
    @Autowired
    private EcgHistoryService ecgHistoryService;

    @GetMapping(value = "/")
    public void sendSms() throws IOException {
        smsService.sendSMStest();
    }

    @GetMapping(value = "/patient/{patientId}")
    public PatientDto getPatient(@PathVariable("patientId") String patientId) throws IOException {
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


    @GetMapping(value = "/patient/update")
    public void updatePatient() throws IOException {
        patientService.updatePatient();
    }

    @GetMapping(value = "/deviceserial")
    public void updateDevice() {
        ecgHistoryService.updateDeviceSerial();
    }


}
