
package com.alivecor.api.controller;


import com.alivecor.data.db.model.ConnectionPlan;
import com.alivecor.data.db.model.TopupPlan;
import com.alivecor.data.dto.MedantaPatientInfoDto;
import com.alivecor.data.dto.request.AddPlanRequest;
import com.alivecor.data.dto.request.CreatePatientRequest;
import com.alivecor.data.dto.request.UpdatePatientRequest;
import com.alivecor.data.dto.resource.PatientResource;
import com.alivecor.data.dto.response.ConnectionDto;
import com.alivecor.data.service.PatientService;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/patients")
public class PatientApi {

    private static final Logger logger = LoggerFactory.getLogger(PatientApi.class);

    @Autowired
    private PatientService patientService;

    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchPatient(@PathVariable(name = "patientUhid") String patientUhid) throws IOException {
        MedantaPatientInfoDto patient = patientService.searchPatient(patientUhid);
        return patient;
    }


    @PutMapping("/{mrn}")
    public void updatePatient(@PathVariable(name = "mrn") String mrn, @RequestBody UpdatePatientRequest patient) throws ParseException {
        logger.info("Update patient --->{}", patient);
        patientService.updatePatient(mrn, patient);
    }


    @GetMapping("/{mrn}")
    public ResponseEntity<PatientResource> fetchPatient(@PathVariable(name = "mrn") String mrn) throws ParseException {
        return new ResponseEntity<>(patientService.fetchPatient(mrn), HttpStatus.OK);
    }


    @PostMapping("/disconnect/{patientUhid}")
    public String disconnectpatient(@PathVariable(name = "patientUhid") String patientUhid) {
        patientService.disconnectPatient(patientUhid);
        return null;
    }

    @PostMapping("/")
    public void createPatient(@RequestBody CreatePatientRequest patientRequest) throws ParseException {
        patientService.createPatient(patientRequest);

    }

    @PostMapping("/plan")
    public void addPlan(@RequestBody AddPlanRequest planRequest) throws ParseException {
        patientService.addPlan(planRequest);
    }

    @GetMapping(value = "/topplan")
    public List<TopupPlan> getAllPlan() {
        List<TopupPlan> topupPlan = patientService.findAll();
        return topupPlan;
    }
}

