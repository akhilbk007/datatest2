package com.alivecor.service.data.service;

import com.alivecor.exception.AlivecorException;
import com.alivecor.service.data.db.model.ConnectionPlan;
import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.repo.ConnectionPlanRepo;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.dto.PatientDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;

@Service
public class PatientConnectionService {
    Logger logger = LoggerFactory.getLogger(PatientConnectionService.class);

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    @Autowired
    private Clock clock;

    @Autowired
    private PatientService patientService;

    public List<PatientConnection> findAll() {
        return patientConnectionRepo.findAll();
    }

    @Transactional
    public void savePatientConnection(Map<String, String> request) {

        try {
            String patientId = request.get("patientId");

            if (patientId != null) {

                PatientDto patientDto = patientService.getPatient(patientId);

                if (patientDto != null) {

                    PatientConnection patientConnection = new PatientConnection();
                    patientConnection.setPatientId(patientId);
                    ConnectionPlan connectionPlan = connectionPlanRepo
                            .findByConnectionCode(patientDto.getPlanId());
                    if (connectionPlan != null) {
                        patientConnection.setPlan(connectionPlan);
                        patientConnection.setEcgConsumed(0);
                        patientConnection.setEcgLeft(connectionPlan.getMaxEcg());
                        patientConnection.setStartDate(clock.millis());
                        if (connectionPlan.getDuration() != -1) {
                            patientConnection.setEndDate(clock.millis() + connectionPlan.getDuration() * 86400000L);
                        }
                        patientConnection.setActive(Boolean.TRUE);

                        try {
                            patientConnectionRepo.save(patientConnection);
                        } catch (DataIntegrityViolationException e) {
                            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                    "database constraint violation", "database constraint violation while " +
                                    "saving patient connection");
                        }

                        logger.info("Saved " + patientId);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AlivecorException(e.getMessage());
        }
    }
}
