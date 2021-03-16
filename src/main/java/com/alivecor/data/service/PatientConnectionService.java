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
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

//    @Autowired
//    private Clock clock;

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

                    ConnectionPlan connectionPlanNew = connectionPlanRepo
                        .findByConnectionCode(patientDto.getPlanId());

                    if (connectionPlanNew != null) {

                        Optional<PatientConnection> patientConnection = patientConnectionRepo.findByPatientIdAndStatus(
                            patientId, PlanStatus.ACTIVE.getValue());

                        if (patientConnection.isPresent()) {
                            logger.info("Active Plan ---> Expired Plan And New Plan ---> Current Plan");

                            ConnectionPlan connectionPlanOld = patientConnection.get().getPlan();

                            if (connectionPlanNew.equals(connectionPlanOld)) {
                                logger.info("Patient wants same plan again");
                            } else {
                                logger.info("Patient wants new plan this time");
                            }
                            patientConnection.get().setStatus(PlanStatus.EXPIRED.getValue());
                            patientConnection.get().setConnectionStatus(false);

                            patientConnectionRepo.save(patientConnection.get());
                        } else {
                            logger.info("No active plan found");
                        }
                        PatientConnection patConn = new PatientConnection();

                        /*
                         ** Storing data in Patient Profile table if not present already
                         */
                        PatientProfile patientProfile;
                        Optional<PatientProfile> patProfile = patientProfileRepo.findByPatientId(patientId);

                        if (patProfile.isPresent()) {
                            patientProfile = patProfile.get();
                        } else {
                            patientProfile = new PatientProfile();
                            patientProfile.setPatientId(patientId);
                            patientProfile.setFirstName(patientDto.getFirstName());
                            patientProfile.setLastName(patientDto.getLastName());
                            patientProfile.setMrn(patientDto.getMrn());
                            patientProfile.setPhone(patientDto.getMobileNo());
                            patientProfile.setEmail(patientDto.getEmail());
                            patientProfile.setDob(patientDto.getDob());
                            patientProfile.setSex(patientDto.getSex());
                            patientProfile.setIsEmail(true);
                            patientProfile.setIsSms(true);

                            try {
                                patientProfileRepo.save(patientProfile);
                            } catch (DataIntegrityViolationException e) {
                                throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                    "database constraint violation", "database constraint violation while " +
                                    "saving patient profile");
                            }
                        }

                        /*
                         ** Storing data in Patient Connection Table
                         */
                        patConn.setPatientId(patientId);
                        patConn.setPlan(connectionPlanNew);
                        patConn.setEcgConsumed(0);
                        patConn.setEcgLeft(connectionPlanNew.getMaxEcg());
                        //patConn.setStartDate(clock.millis());
                        patConn.setStartDateTimestamp(Utils.getDate(0));
                        if (connectionPlanNew.getDuration() != -1) {
                            //patConn.setEndDate(clock.millis() + connectionPlanNew.getDuration() * 86400000L);
                            patConn.setEndDateTimestamp(Utils.getDate(connectionPlanNew.getDuration()));
                        }
                        patConn.setConnectionStatus(Boolean.TRUE);
                        patConn.setStatus(PlanStatus.ACTIVE.getValue());
                        patConn.setEcgFromPlan(connectionPlanNew.getMaxEcg());
                        patConn.setPatientProfile(patientProfile);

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