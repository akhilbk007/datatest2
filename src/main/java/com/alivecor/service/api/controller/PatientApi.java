package com.alivecor.service.api.controller;


import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patients")
public class PatientApi {

    @Autowired
    private PatientService patientService;

    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchMedantaPatient(@PathVariable(name ="patientUhid") String patientUhid)
    {
       MedantaPatientInfoDto patient = patientService.searchMedantaPatient(patientUhid);
        return patient;
    }
}
