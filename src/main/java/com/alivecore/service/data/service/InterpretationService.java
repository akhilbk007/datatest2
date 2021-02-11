package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.Interpretation;
import com.alivecore.service.data.db.repo.InterpretationRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class
InterpretationService {
    Logger logger = LoggerFactory.getLogger(InterpretationService.class);

    @Autowired
    private InterpretationRepo interpretationRepo;

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

    public Interpretation saveInterpretation() {
        Interpretation interpretation = new Interpretation();
        interpretation.setId(129L);
        interpretation.setHistoryId(1234);
        interpretation.setRemarks("Ecg was normal");
        interpretation.setTimestamp(12344);

        interpretationRepo.save(interpretation);

        sendInterpretationEmail();
        sendInterpretationSms();

        return interpretation;

    }

    private void sendInterpretationSms() {
        logger.info("Email Sent");
    }

    private void sendInterpretationEmail() {

        logger.info("SMS sent");
    }


}
