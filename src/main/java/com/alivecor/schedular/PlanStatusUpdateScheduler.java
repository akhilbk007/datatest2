/**
 * This Scheduler is used to mark the status of the
 * plan as Active & Expire based upon the plan startDate and endDate
 */
package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class PlanStatusUpdateScheduler {

    Logger logger = LoggerFactory.getLogger(PlanStatusUpdateScheduler.class);

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Kolkata")
    public void start() {
        DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss:SSS Z");
        logger.info(" Scheduler Started At -->{}", dateFormat.format(new Date()));

        findAndUpdateActivePlan();
        findAndUpdateFuturePlan();

        logger.info(" Scheduler Ended At -->{}", dateFormat.format(new Date()));
    }

    /**
     * Mark the plan status as expire if the plan endDate is one day less then the currentDate
     */
    public void findAndUpdateActivePlan() {
        Date currentDate = Utils.getDayStartTime(new Date(), 0);
        Date endDate = Utils.getDayStartTime(new Date(), -1);
        logger.info("EndDate --{}", endDate);
        List<PatientConnection> activePlan = patientConnectionRepo.findByEndDateTimestamp(endDate, currentDate);
        logger.info("Active Plan -->{}", activePlan);
        if (activePlan != null && !activePlan.isEmpty()) {
            for (PatientConnection patient : activePlan) {
                markPlanStatusExpire(patient);
            }
        } else {
            logger.info("There are no  Active plan to be marked expired");
        }
    }

    public void markPlanStatusExpire(PatientConnection patientConnection) {
        logger.info("Inside mark plan status method ");
        patientConnection.setStatus(PlanStatus.Expire);
        logger.info("After setting status --> {}", patientConnection);
        patientConnectionRepo.save(patientConnection);
        logger.info("Making Active plan Expired");
    }

    public void markPlanStatusActive(PatientConnection patientConnection) {
        patientConnection.setStatus(PlanStatus.Active);
        patientConnectionRepo.save(patientConnection);
        logger.info("Making Future plan as Active");
    }

    /**
     * Mark the plan status as Active if the startDate of the future plan is same as the currentDate
     */
    public void findAndUpdateFuturePlan() {

        Date startDate = Utils.getDayStartTime(new Date(), 0);
        Date nextDate = Utils.getDayStartTime(startDate, 1);
        logger.info("StartDate --> {}", startDate);
        List<PatientConnection> futurePlan = patientConnectionRepo.findByStartDateTimestamp(startDate, nextDate);
        logger.info("Future Plans --> {}", futurePlan);

        if (futurePlan != null && !futurePlan.isEmpty()) {
            for (PatientConnection patient : futurePlan) {
                markPlanStatusActive(patient);
            }
        } else {
            logger.info("There are no future plans to be marked Active");
        }
    }
}