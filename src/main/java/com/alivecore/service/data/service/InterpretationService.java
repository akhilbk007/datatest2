package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.model.Interpretation;
import com.alivecore.service.data.db.repo.EcgHistoryRepo;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import com.alivecore.service.data.db.repo.InterpretationRepo;
import com.alivecore.service.data.dto.PatientDto;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Service
public class
InterpretationService {
    Logger logger = LoggerFactory.getLogger(InterpretationService.class);

    @Autowired
    private InterpretationRepo interpretationRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    @Autowired
    private Clock clock;

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

    @Transactional
    public void saveInterpretation(String recordingId , String remarks) {

        logger.info("Inside saveInterpretation()"  +recordingId +"  " +remarks);
        EcgHistory ecgHistory = ecgHistoryRepo.findByRecordingId(recordingId);
        logger.info("Id of the ecg is recieved" +ecgHistory);
        Interpretation interpretation = new Interpretation();
        interpretation.setHistory(ecgHistory);
        interpretation.setTimestamp(clock.millis());
        interpretation.setRemarks(remarks);
        logger.info("Interpretation "+interpretation);

        interpretationRepo.save(interpretation);
        logger.info("New Interpretation Saved " +interpretation);

        PatientDto patientDto = new PatientDto();
        EmailTemplate emailTemplate = new EmailTemplate();

        if(remarks == "No major abnormality requiring immediate medical attention") {
            emailTemplate = emailTemplateRepo.findByCode("A2");

        }
        else if(remarks == "Emergency cardiac consultation needed. Our cardiologist will advise")
        {
            emailTemplate = emailTemplateRepo.findByCode("A3");
        }
        else if(remarks =="Meet your Doctor for checkup")
        {
            emailTemplate = emailTemplateRepo.findByCode("A4");
        }

        String template = emailTemplate.getTemplate();

        if (template != null) {
            String message = emailTemplate.getTemplate().replace("__name__",
                    patientDto.getFirstName() + " " + patientDto.getLastName());
            String recieverMail = patientDto.getEmail();
            String subject = "New Interpretation";
            MandrillMessage mandrillMessage = new MandrillMessage();
            mandrillMessage.setHtml(message);
            emailService.sendEmailExample(recieverMail, mandrillMessage, subject);

        }


    }

}