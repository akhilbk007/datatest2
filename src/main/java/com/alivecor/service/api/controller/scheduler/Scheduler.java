package com.alivecor.service.api.controller.scheduler;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.util.definition.PlanStatus;
import com.alivecor.service.util.definition.Utils;
import com.alivecor.util.definition.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Calendar;
import java.util.List;

@Service
public class Scheduler {

    Logger logger = LoggerFactory.getLogger(Scheduler.class);

    private Calendar calendar;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @PostConstruct
    public void start() {
        calendar = Utils.getCalendar();
        logger.info(" Scheduler Started At --> {}", calendar.getTimeInMillis());

        findAndUpdateActivePlan();
        findAndUpdateFuturePlan();

        logger.info(" Scheduler Ended At --> {}", calendar.getTimeInMillis());

    }

    public void findAndUpdateActivePlan() {

        long endDate = calendar.getTimeInMillis() - 86400000L;
        logger.info("EndDate --{} ", endDate);
        List<PatientConnection> activePlan = patientConnectionRepo.findByEndDate(endDate);
        logger.info("Active Plan -->{}", activePlan);
        if (activePlan != null && !activePlan.isEmpty()) {
            for (PatientConnection patient : activePlan) {
                markPlanStatusExpire(patient);
            }
        }
    }

    public void markPlanStatusExpire(PatientConnection patientConnection) {
        logger.info("Inside mark plan status method ");
       /* long previousDate = calendar.getTimeInMillis() - 86400000L;
        logger.info("Previous Date --{}", previousDate);*/
            logger.info("Before setting status --> {}", patientConnection);
            patientConnection.setStatus(PlanStatus.EXPIRED);
            logger.info("After setting status --> {}", patientConnection);
            patientConnectionRepo.save(patientConnection);
            logger.info("Making Active plan Expired");

    }

    public void markPlanStatusActive(PatientConnection patientConnection) {
        long currentDate = calendar.getTimeInMillis();
        long startDate = patientConnection.getStartDate();
        patientConnection.setStatus(PlanStatus.ACTIVE);
        patientConnectionRepo.save(patientConnection);
        logger.info("Making Future plan as Active");

    }

    public void findAndUpdateFuturePlan() {
        long startDate = calendar.getTimeInMillis();

        List<PatientConnection> futurePlan = patientConnectionRepo.findByStartDate(startDate);
        logger.info("Future Plans--{}", futurePlan);
        {
            if (futurePlan != null && !futurePlan.isEmpty()) {
                for (PatientConnection patient : futurePlan) {
                    markPlanStatusActive(patient);
                }
            }

        }
    }

}

