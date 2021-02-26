
package com.alivecor.service.api.controller;


import com.alivecor.service.data.db.model.PatientProfile;
import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.resources.PatientRequest;
import com.alivecor.service.data.service.PatientProfileService;
import com.alivecor.service.data.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patients")
public class PatientApi {

    private static final Logger logger = LoggerFactory.getLogger(PatientApi.class);

    @Autowired
    private PatientService patientService;

    @Autowired
    private PatientProfileService patientProfileService;

    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchMedantaPatient(@PathVariable(name ="patientUhid") String patientUhid)
    {
       MedantaPatientInfoDto patient = patientService.searchMedantaPatient(patientUhid);
        return patient;
    }

    @PutMapping("/{mrn}")
    public void updatePatient(@PathVariable(name="mrn")String mrn, @RequestBody PatientRequest patient)
    {
        logger.info("Update patient --->{}", patient);
        patientProfileService.updatePatient(mrn,patient);
    }
}

