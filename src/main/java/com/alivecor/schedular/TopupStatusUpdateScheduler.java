package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientTopupHistory;
import com.alivecor.data.db.repo.PatientTopupHistoryRepo;
import com.alivecor.utils.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TopupStatusUpdateScheduler {

    Logger logger = LoggerFactory.getLogger(TopupStatusUpdateScheduler.class);

    @Autowired
    PatientTopupHistoryRepo patientTopupHistoryRepo;

    @PostConstruct
    public void start() {
        Date currentDate = new Date();
//        Date endDate = currentDate;
        Date startDate = updateDate(currentDate, -1);
        Date endDate = updateDate(currentDate, 0);
        logger.info("Start method called at time currentDate--->{}, endDate---->{}, startDate: {}", currentDate,
            endDate, startDate);
        Optional<PatientTopupHistory> topByExpiry = patientTopupHistoryRepo.findTopByExpiry(startDate, endDate);
        if (!topByExpiry.isEmpty()) {
            topByExpiry.stream().forEach(
                topUp -> {
                    logger.info("topup data->{}", topUp.toString());
//                    {id=1, patientConnection=PatientConnection{id=1, patientId='ddddd', startDate=454545545,
//                    ecgConsumed=10, ecgLeft=10, plan=ConnectionPlan{id=1, connectionCode='med-001', maxEcg=20,
//                    duration=30, name='med-001', isActive=true}, connectionStatus=true, endDate=44444444,
//                    patientProfile=null, planStatus='null', ecgFromPlan=20, startDateTimestamp=2021-03-17 10:49:48.0,
//                    endDateTimestamp=2021-04-16 10:48:00.0}, ecgTopup=5, topupTimestamp=2021-03-16 17:59:48.428,
//                    operator=User(id=1, email=vikram.kumar@daffodilsw.com, role=USER, isActive=true,
//                    mobileNo=8527809821, apiKey=45389c8c-10f0-41a9-a9f3-8ed98add4afb, createdAt=1615980257920),
//                    expireTimestamp=2021-03-17 05:30:00.0}
                    String status = topUp.getPatientConnection().getStatus();
                    if (status == PlanStatus.EXPIRED.getValue()) {
//                        do nothing plan already expired
                        logger.info("Plan already expired. So nothing is done with topup");
                    } else if (status == PlanStatus.ACTIVE.getValue()) {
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
                        int diff = ecgFromPlan + prevToups + ecgTopUp - ecgConsumed;
                        logger.info("no.of ecg need to subtract from ecg left :->{}", diff);
//                        to do -update no. of ecg left in patient connection table


                    }
                }
            );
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
