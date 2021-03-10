package com.alivecor.data.service;

import com.alivecor.data.db.model.ConnectionPlan;
import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.data.db.repo.ConnectionPlanRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.PatientProfileRepo;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    public List<PatientConnection> findAll() {
        return patientConnectionRepo.findAll();
    }

    @Transactional
    public void savePatientConnection(Map<String, String> request) {

        try {
            logger.info("Inside Save-Patient-Connection");
            String patientId = request.get("patientId");

            if (patientId != null) {

                PatientDto patientDto = patientService.getPatient(patientId);

                if (patientDto != null) {

                    Optional<PatientConnection> patientConnection = patientConnectionRepo.findByPatientIdAndStatus(patientId,
                        PlanStatus.ACTIVE);

                    if (patientConnection.isPresent()) {

                        logger.info("Active Plan ---> Expired Plan And New Plan ---> Current Plan");

                        ConnectionPlan connectionPlanNew = connectionPlanRepo
                            .findByConnectionCode(patientDto.getPlanId());

                        ConnectionPlan connectionPlanOld = patientConnection.get().getPlan();

                        if (connectionPlanNew.equals(connectionPlanOld)) {
                            logger.info("Same Plan Again");
                        } else {
                            logger.info("Plan updated");
                        }
                        patientConnection.get().setStatus(PlanStatus.EXPIRED);
                        patientConnection.get().setActive(false);

                        patientConnectionRepo.save(patientConnection.get());

                    } else {
                        logger.info("No active plan found");
                    }
                    PatientConnection patConn = new PatientConnection();
                    patConn.setPatientId(patientId);
                    ConnectionPlan connectionPlan = connectionPlanRepo
                        .findByConnectionCode(patientDto.getPlanId());
                    if (connectionPlan != null) {

                        Optional<PatientProfile> patientProfile = patientProfileRepo.findByPatientId(patientId);


                        patConn.setPlan(connectionPlan);
                        patConn.setEcgConsumed(0);
                        patConn.setEcgLeft(connectionPlan.getMaxEcg());
                        patConn.setStartDate(clock.millis());
                        if (connectionPlan.getDuration() != -1) {
                            patConn.setEndDate(clock.millis() + connectionPlan.getDuration() * 86400000L);
                        }
                        patConn.setActive(Boolean.TRUE);
                        patConn.setStatus(PlanStatus.ACTIVE);

                        try {
                            patientConnectionRepo.save(patConn);
                        } catch (DataIntegrityViolationException e) {
                            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                "database constraint violation", "database constraint violation while " +
                                "saving patient connection");
                        }

                        logger.info("Saved " + patientId);
                    }
                } else {
                    throw new AlivecorException(AlivecorException.Reason.NotFound, "Invalid Patient Id", "Patient not found with this Patient Id");
                }
            } else {
                throw new AlivecorException(AlivecorException.Reason.NotFound, "Patient Id not found", "Didn't get patientId in webhook");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AlivecorException(e.getMessage());
        }
    }
}
