package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientProfile;
import com.alivecor.service.data.db.model.PatientTopup;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.PatientProfileRepo;
import com.alivecor.service.data.db.repo.PatientTopupRepo;
import com.alivecor.service.data.dto.resources.PatientRequest;
import com.alivecor.service.remoteclient.PostClient;
import com.alivecor.service.util.definition.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientProfileService {

    private static final Logger logger = LoggerFactory.getLogger(PatientProfileService.class);

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    @Autowired
    private PostClient postClient;

    @Autowired
    private PatientTopupRepo patientTopupRepo;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    public void updatePatient(String mrn, PatientRequest patient) {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(mrn);
        logger.info("Patient profile -->{}", patientProfile);
        if (patientProfile != null) {
            String dob = patientProfile.getDob();
            postClient.createKardiaPatient(patient.getMrn(), patient.getPhone(), patient.getEmail(), dob);
            patientProfile.setMrn(patient.getMrn());
            patientProfile.setPhone(patient.getPhone());
            patientProfile.setEmail(patient.getEmail());
            patientProfile.setSms(patient.isSms());
            patientProfile.setEmail(patient.isEmail());
            patientProfileRepo.save(patientProfile);
            logger.info("Patient Profile object saved---->{}", patientProfile);
            Long patientProfileId = patientProfile.getId();
            PatientConnection patientConnection = patientConnectionRepo.findByPatientProfileAndStatus(patientProfile,
                                                                                  PlanStatus.ACTIVE);
           /*
            For updating existing topup plan

            Long patientConnectionId = patientConnection.getId();
            PatientTopup patientTopup = patientTopupRepo.findByPatientConnectionId(patientConnectionId);
            patientTopup.setEcgTopup(patient.getEcgTopup());
            patientTopupRepo.save(patientTopup);
            logger.info("PatientTopup Object saved -->{}", patientTopup);
           */

            PatientTopup patientTopup1 = new PatientTopup();
            patientTopup1.setPatientConnection(patientConnection);
            patientTopup1.setEcgTopup(patient.getEcgTopup());
            patientTopupRepo.save(patientTopup1);
            logger.info("PatientTopup Object saved -->{}", patientTopup1);

        }
    }
}

