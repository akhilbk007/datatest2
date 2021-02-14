package com.alivecore.service.data.service;

import com.alivecore.service.data.dto.PatientDto;
import org.springframework.stereotype.Service;

@Service
public class PatientService {

    public PatientDto getPatient(String patirntId) {
        PatientDto patientDto = new PatientDto();
        patientDto.setPatientId("test-1");
        patientDto.setSex(0);
        patientDto.setMobileNo("8527809821");
        patientDto.setPlanId("MED-001");
        patientDto.setPatientId(patirntId);
        patientDto.setEmail("gayathri.rajan@unthinkable.co");
        patientDto.setFirstName("Gayathri");
        patientDto.setLastName("Rajan");
        patientDto.setMrn("test-001");
        return patientDto;
    }

}
