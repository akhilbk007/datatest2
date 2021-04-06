
package com.alivecor.api.controller;


import com.alivecor.data.db.model.TopupPlan;
import com.alivecor.data.dto.MedantaPatientInfoDto;
import com.alivecor.data.dto.request.AddPlanRequest;
import com.alivecor.data.dto.request.CreatePatientRequest;
import com.alivecor.data.dto.request.UpdatePatientRequest;
import com.alivecor.data.dto.resource.PatientResource;
import com.alivecor.data.service.PatientService;
import com.alivecor.data.service.TopupPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/api/patients")
public class PatientApi {

    private static final Logger logger = LoggerFactory.getLogger(PatientApi.class);

    @Autowired
    private PatientService patientService;

    @Autowired
    private TopupPlanService topupPlanService;

    /**
     * @param patientUhid
     * @return - this api is used to fetch patient from medanta based upon the given uhid
     * @throws IOException
     */
    @GetMapping("/medanta-patient/{patientUhid}")
    public MedantaPatientInfoDto searchPatient(@PathVariable(name = "patientUhid") String patientUhid) throws IOException {
        MedantaPatientInfoDto patient = patientService.searchPatient(patientUhid);
        return patient;
    }

    /**
     * This api is used to update existing patient and topup details
     *
     * @param mrn
     * @param patient
     * @throws ParseException
     */
    @PutMapping("/{mrn}")
    public void updatePatient(@PathVariable(name = "mrn") String mrn, @RequestBody UpdatePatientRequest patient) throws ParseException {
        logger.info("Update patient --->{}", patient);
        patientService.updatePatient(mrn, patient);
    }

    /**
     * @param mrn
     * @return - This api is used to fetch patient from DF Db
     * @throws ParseException
     */
    @GetMapping("/{mrn}")
    public ResponseEntity<PatientResource> fetchPatient(@PathVariable(name = "mrn") String mrn) throws ParseException {
        return new ResponseEntity<>(patientService.fetchPatient(mrn), HttpStatus.OK);
    }

    /**
     * This api is used to deactivate a patient
     *
     * @param patientUhid
     */
    @PostMapping("/disconnect/{patientUhid}")
    public String disconnectpatient(@PathVariable(name = "patientUhid") String patientUhid) {
        patientService.disconnectPatient(patientUhid);
        return null;
    }

    /**
     * This api is used to create patient in Kpro , mobile and DF db
     *
     * @param patientRequest
     * @throws ParseException
     */
    @PostMapping("/")
    public void createPatient(@RequestBody CreatePatientRequest patientRequest) throws ParseException {
        patientService.createPatient(patientRequest);

    }

    /**
     * This api is used to add a new plan for the patient
     *
     * @param planRequest
     * @throws ParseException
     */
    @PostMapping("/plan")
    public void addPlan(@RequestBody AddPlanRequest planRequest) throws ParseException {
        patientService.addPlan(planRequest);
    }

    /**
     * This api is used to return list of all topup plans
     *
     * @return - List<TopupPlan>
     */
    @GetMapping(value = "/topplan")
    public List<TopupPlan> getAllPlan() {
        List<TopupPlan> topupPlan = topupPlanService.findAll();
        return topupPlan;
    }
}

