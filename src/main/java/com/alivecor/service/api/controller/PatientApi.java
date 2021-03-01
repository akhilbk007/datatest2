package com.alivecor.service.api.controller;


import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.data.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
public class PatientApi {

    @Autowired
    private PatientService patientService;

    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchMedantaPatient(@PathVariable(name = "patientUhid") String patientUhid) {
        MedantaPatientInfoDto patient = patientService.searchMedantaPatient(patientUhid);
        return patient;
    }

    @GetMapping("/{mrn}")
    public ResponseEntity<PatientResource> fetchPatient(@PathVariable(name = "mrn") String mrn) {
        return new ResponseEntity<>(patientService.fetchPatient(mrn), HttpStatus.OK);
    }
}
