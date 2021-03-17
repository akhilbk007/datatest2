
package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class PlanStatusUpdateScheduler {

    Logger logger = LoggerFactory.getLogger(PlanStatusUpdateScheduler.class);

    private Calendar calendar;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    private Date date;

    @PostConstruct
    public void start() {
        calendar = Utils.getCalendar();
        logger.info(" Scheduler Started At -->{}", calendar.getTime());

        findAndUpdateActivePlan();
        findAndUpdateFuturePlan();

        logger.info(" Scheduler Ended At -->{}", calendar.getTime());
    }

    public void findAndUpdateActivePlan() {
        Date currentDate = calendar.getTime();
        Date endDate = new Date(currentDate.getTime() - Duration.ofDays(1).toMillis());
        logger.info("EndDate --{}", endDate);
        List<PatientConnection> activePlan = patientConnectionRepo.findByEndDateTimestamp(endDate);
        logger.info("Active Plan -->{}", activePlan);
        if (activePlan != null && !activePlan.isEmpty()) {
            for (PatientConnection patient : activePlan) {
                markPlanStatusExpire(patient);
            }
        } else {
            logger.info("There are no  Active plan to be marked expired");
            throw new AlivecorException(AlivecorException.Reason.NotFound, "No Active plans",
                    "Currently there is no active plans available to be marked expired");
        }
    }

    public void markPlanStatusExpire(PatientConnection patientConnection) {
        logger.info("Inside mark plan status method ");
        logger.info("Before setting status --> {}", patientConnection);
        patientConnection.setStatus(PlanStatus.EXPIRED.getValue());
        logger.info("After setting status --> {}", patientConnection);
        patientConnectionRepo.save(patientConnection);
        logger.info("Making Active plan Expired");
    }

    public void markPlanStatusActive(PatientConnection patientConnection) {
        long currentDate = calendar.getTimeInMillis();
        long startDate = patientConnection.getStartDate();
        patientConnection.setStatus(PlanStatus.ACTIVE.getValue());
        patientConnectionRepo.save(patientConnection);
        logger.info("Making Future plan as Active");
    }

    public void findAndUpdateFuturePlan() {
        // long startDate = calendar.getTimeInMillis();
        Date startDate = calendar.getTime();
        logger.info("StartDate --{}", startDate);
        List<PatientConnection> futurePlan = patientConnectionRepo.findByStartDateTimestamp(startDate);
        logger.info("Future Plans--{}", futurePlan);

        if (futurePlan != null && !futurePlan.isEmpty()) {
            for (PatientConnection patient : futurePlan) {
                markPlanStatusActive(patient);
            }
        } else {
            logger.info("There are no future plans to be marked Active");
            throw new AlivecorException(AlivecorException.Reason.NotFound, "No Future plans",
                    "Currently there is no future plans available to be marked active");
        }
    }
}