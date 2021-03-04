package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientProfile;
import com.alivecor.service.data.db.model.PatientTopup;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.PatientProfileRepo;
import com.alivecor.service.data.db.repo.PatientTopupRepo;
import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.data.dto.resources.PatientRequest;
import com.alivecor.service.remoteclient.GetClient;
import com.alivecor.service.remoteclient.MedantaGetClient;
import com.alivecor.service.remoteclient.PostClient;
import com.alivecor.service.util.definition.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {
    @Autowired
    private GetClient getClient;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private MedantaGetClient medantaGetClient;

    @Autowired
    private PostClient postClient;

    @Autowired
    private PatientTopupRepo patientTopupRepo;


    @Autowired
    PatientProfileRepo patientProfileRepo;

    Logger logger = LoggerFactory.getLogger(PatientService.class);

    public PatientDto getPatient(String patientId) {
    /* PatientDto patientDto = new PatientDto();
        patientDto.setPatientId("test-1");
        patientDto.setSex(0);
        patientDto.setMobileNo("9500608917");
        patientDto.setPlanId("MED-001");
        patientDto.setPatientId(patientId);
        patientDto.setEmail("gayathri.rajan@unthinkable.co");
        patientDto.setFirstName("Gayathri");
        patientDto.setLastName("Rajan");
        patientDto.setMrn("test-001");
        return patientDto;*/
        return getClient.getPatient(patientId);
    }


    public MedantaPatientInfoDto searchPatient(String patientUhid) {
        return medantaGetClient.getPatient(patientUhid);
    }

    public PatientResource fetchPatient(String mrn) {
        return patientConnectionRepo.fetchPatient(mrn);
    }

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
            //  Long patientProfileId = patientProfile.getId();
            List<PatientConnection> patientConnection = patientConnectionRepo.findByPatientProfileAndStatus(patientProfile,
                    PlanStatus.ACTIVE);
            if(!patientConnection.isEmpty() && patientConnection.size() > 0) {
                PatientConnection patientConnection1 = patientConnection.get(0);
                PatientTopup patientTopup1 = new PatientTopup();
                patientTopup1.setPatientConnection(patientConnection1);
                patientTopup1.setEcgTopup(patient.getEcgTopup());
                patientTopupRepo.save(patientTopup1);
                logger.info("PatientTopup Object saved -->{}", patientTopup1);
            }

        }
    }
}
