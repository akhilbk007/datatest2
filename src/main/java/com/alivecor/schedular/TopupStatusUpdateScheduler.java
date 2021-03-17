package com.alivecor.schedular;

import com.alivecor.data.db.model.PatientTopupHistory;
import com.alivecor.data.db.repo.PatientTopupHistoryRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.Optional;

@Service
public class TopupStatusUpdateScheduler {

    Logger logger = LoggerFactory.getLogger(TopupStatusUpdateScheduler.class);

    @Autowired
    PatientTopupHistoryRepo patientTopupHistoryRepo;

    @PostConstruct
    public void start() {
        Date currentDate = new Date();
        logger.info("Start method called at time....{}", currentDate);
        Optional<PatientTopupHistory> topByExpiry = patientTopupHistoryRepo.findTopByExpiry(currentDate, currentDate);
        if (!topByExpiry.isEmpty()) {

        }
    }
}
