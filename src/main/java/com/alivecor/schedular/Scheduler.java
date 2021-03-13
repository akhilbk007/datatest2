/*
package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientConnection;

import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class Scheduler {

    Logger logger = LoggerFactory.getLogger(Scheduler.class);

    private Calendar calendar;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    private Date date;

    @PostConstruct
    public void start() {
        calendar = Utils.getCalendar();
        logger.info(" Scheduler Started At --> {}", date);

        findAndUpdateActivePlan();
        findAndUpdateFuturePlan();

        logger.info(" Scheduler Ended At --> {}", date);

    }

    public void findAndUpdateActivePlan() {

      */
/*  DateFormat dform = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
       Date date = new Date();*//*


        //long endDate = calendar.getTimeInMillis() - 86400000L;
        Date currentDate = new Date();
        Date endDate = new Date(currentDate.getTime() - Duration.ofDays(1).toMillis());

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
       */
/* long previousDate = calendar.getTimeInMillis() - 86400000L;
        logger.info("Previous Date --{}", previousDate);*//*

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
       // long startDate = calendar.getTimeInMillis();
        Date startDate = new Date();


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

*/
