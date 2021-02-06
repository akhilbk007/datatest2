package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import com.alivecore.service.data.dto.PatientDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientConnectionService {
    Logger logger = LoggerFactory.getLogger(PatientConnectionService.class);

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    public List<PatientConnection> findAll() {
        return patientConnectionRepo.findAll();
    }

    public void savePatientConnection() {

        PatientDto patientDto = new PatientDto("P-01", "MR01", "01-01-1998",
            "test@gmail.com", "Test", "Patient", 0);

        PatientConnection patientConnection = new PatientConnection();
        patientConnection.setPatientId(patientDto.getId());
        patientConnection.setStartDate(1612505608787L);
        patientConnection.setEcgConsumed(0);
        patientConnection.setEcgLeft(10);
        ConnectionPlan connectionPlan = new ConnectionPlan();
        connectionPlan.setId(1L);
        connectionPlan.setMaxDays("30");
        connectionPlan.setMaxEcg("30");
        connectionPlan.setConnectionCode("C-01");
        connectionPlan.setDescription("test");
        patientConnection.setPlan(connectionPlan);
        patientConnection.setActive(Boolean.TRUE);

        patientConnectionRepo.save(patientConnection);
        logger.info("Saved");
    }

}
