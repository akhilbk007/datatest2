package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientTopupHistory;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.PatientTopupHistoryRepo;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TopupStatusUpdateScheduler {

    Logger logger = LoggerFactory.getLogger(TopupStatusUpdateScheduler.class);

    @Autowired
    PatientTopupHistoryRepo patientTopupHistoryRepo;

    @Autowired
    PatientConnectionRepo patientConnectionRepo;

    //@PostConstruct
    @Scheduled(cron = "0 10 00 * * ?", zone = "Asia/Kolkata")
    public void start() {
        try {
            Date currentDate = new Date();
            Date startDate = updateDate(currentDate, -1);
            Date endDate = updateDate(currentDate, 0);
            Date date = Utils.getISTDate();
            logger.info("date---->{}", date);
            logger.info("Start method called at time currentDate--->{}, endDate---->{}, startDate: {}", currentDate,
                endDate, startDate);
            Optional<PatientTopupHistory> topByExpiry = patientTopupHistoryRepo.findTopByExpiry(startDate, endDate);
            if (!topByExpiry.isEmpty()) {
                topByExpiry.stream().forEach(
                    topUp -> {
                        logger.info("topup data->{}", topUp.toString());
                        PlanStatus status = topUp.getPatientConnection().getStatus();
                        if (status == PlanStatus.Expire) {
//                        do nothing plan already expired
                            logger.info("Plan already expired. So nothing is done with topup");
                        } else if (status == PlanStatus.Active) {
                            logger.info("Plan is current plan");
                            int ecgConsumed = topUp.getPatientConnection().getEcgConsumed();
                            int ecgLeft = topUp.getPatientConnection().getEcgLeft();
                            int ecgFromPlan = topUp.getPatientConnection().getEcgFromPlan();
                            int ecgTopUp = topUp.getEcgTopup();
                            logger.info("ecgConsumed :-> {},ecgLeft :->{}, ecgFromPlan--->{},ecgTopUp---->{}", ecgConsumed,
                                ecgLeft, ecgFromPlan, ecgTopUp);
                            Long patientConnId = topUp.getPatientConnection().getId();
                            Long topUpId = topUp.getId();

                            int prevToups = fetchPrevToups(endDate, patientConnId, topUpId);
//                            int diff = (ecgFromPlan + prevToups + ecgTopUp) - (ecgFromPlan + ecgConsumed);
                            int diff = (ecgConsumed + ecgLeft) - (ecgFromPlan + prevToups);
                            logger.info("no.of ecg need to subtract from ecg left :->{}", diff);
                            int ecgLeftAfterDeduction = ecgLeft > 0 ? ecgLeft - diff : ecgLeft;
                            logger.info("Topup scheduler : going to update ecg left for patient ->: {} and old ecgleft ->:" +
                                    "{} new ecg left ->:{} ", topUp.getPatientConnection().getPatientId(), ecgLeft,
                                ecgLeftAfterDeduction);
                            PatientConnection patientConnection = topUp.getPatientConnection();
                            patientConnection.setEcgLeft(ecgLeftAfterDeduction);

                            patientConnectionRepo.save(patientConnection);
                        }
                    }
                );
            }
        } catch (Throwable exception) {
            logger.error("TopupStatusUpdateScheduler exception", exception);
        }
    }

    private int fetchPrevToups(Date endDate, Long patientConnId, Long topUpId) {
        AtomicInteger sumPrevTopUp = new AtomicInteger();
        Optional<PatientTopupHistory> prevTopups = patientTopupHistoryRepo.findByPrevTopup(patientConnId, topUpId,
            endDate);
        if (prevTopups.isPresent()) {
            prevTopups.stream().forEach(
                prevTopup -> {
                    logger.info("prev top up corresponding this plan :->{}", prevTopup.getEcgTopup());
                    sumPrevTopUp.set(sumPrevTopUp.get() + prevTopup.getEcgTopup());
                }
            );
        }
        return sumPrevTopUp.get();
    }

    private Date updateDate(Date dt, int days) {
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(dt);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.add(Calendar.DATE, days);
        date = c.getTime();
        return date;
    }
}
