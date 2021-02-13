package com.alivecore.service.data.service;

import com.alivecore.service.data.dto.PatientDto;
import com.alivecore.service.remoteclient.GetClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientService {
    @Autowired
    private GetClient getClient;

    public PatientDto getPatient(String patientId) {
//        PatientDto patientDto = new PatientDto();
//        patientDto.setPatientId("test-1");
//        patientDto.setSex(0);
//        patientDto.setMobileNo("8527809821");
//        patientDto.setPlanId("MED-001");
//        patientDto.setPatientId(patirntId);
//        patientDto.setEmail("vikram.kumar@daffodilsw.com");
//        patientDto.setFirstName("Vikram");
//        patientDto.setLastName("Kumar");
//        patientDto.setMrn("test-001");
//        return patientDto;
        return getClient.getPatient(patientId);
    }

}
