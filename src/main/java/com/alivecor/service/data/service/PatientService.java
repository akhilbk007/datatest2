package com.alivecor.service.data.service;

import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.remoteclient.GetClient;
import com.alivecor.service.remoteclient.MedantaGetClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientService {
    @Autowired
    private GetClient getClient;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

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

    @Autowired
    private MedantaGetClient medantaGetClient;

    public MedantaPatientInfoDto searchMedantaPatient(String patientUHID) {
        return medantaGetClient.getPatient(patientUHID);
    }

    public PatientResource fetchPatient(String mrn) {
        return patientConnectionRepo.fetchPatient(mrn);
    }
}
