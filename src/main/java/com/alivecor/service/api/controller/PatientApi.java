
package com.alivecor.service.api.controller;


import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.request.CreatePatientRequest;
import com.alivecor.service.data.dto.request.DisconnectPatient;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.data.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/patients")
public class PatientApi {

    private static final Logger logger = LoggerFactory.getLogger(PatientApi.class);

    @Autowired
    private PatientService patientService;

//    @Autowired
//    private PatientProfileService patientProfileService;

    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchMedantaPatient(@PathVariable(name = "patientUhid") String patientUhid) {
        MedantaPatientInfoDto patient = patientService.searchMedantaPatient(patientUhid);
        return patient;
    }


//    @PutMapping("/{mrn}")
//    public void updatePatient(@PathVariable(name = "mrn") String mrn, @RequestBody UpdatePatientRequest patient) {
//        logger.info("Update patient --->{}", patient);
//        patientProfileService.updatePatient(mrn, patient);
//    }

    @GetMapping("/{mrn}")
    public ResponseEntity<PatientResource> fetchPatient(@PathVariable(name = "mrn") String mrn) {
        return new ResponseEntity<>(patientService.fetchPatient(mrn), HttpStatus.OK);
    }


    @PostMapping("/disconnect")
    public String  disconnectpatient(@RequestBody DisconnectPatient disconnectPatient) {
        patientService.disconnectPatient(disconnectPatient);
        return null;
    }

    @PostMapping("/")
    public void createPatient(@RequestBody CreatePatientRequest patientRequest) {
        patientService.createPatient(patientRequest);

    }
}

