package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.model.Interpretation;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import com.alivecore.service.data.db.repo.InterpretationRepo;
import com.alivecore.service.data.dto.PatientDto;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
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

    @Autowired
    private EmailService emailService;

    @Autowired
    private PatientService patientService;

    private EmailTemplateRepo emailTemplateRepo;

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

    /*public Interpretation saveInterpretation(String patientId) {
        Interpretation interpretation = new Interpretation();
        interpretation.setHistoryId(1234);
        interpretation.setRemarks("Ecg was normal");
        interpretation.setTimestamp(12344);

       // interpretationRepo.save(interpretation);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate = emailTemplateRepo.findById(1L);
        String template = emailTemplate.getTemplate();

        PatientDto patientDto = patientService.getPatient(patientId);
        String recieverMail = patientDto.getEmail();
       // String content = "<h1>Doctor Interpretation for ECG recording</h1><br />Ecg was normal";
        String subject = "New Interpretation";


        MandrillMessage message = new MandrillMessage();
        message.setHtml(template);
        emailService.sendEmailExample(recieverMail ,message , subject);

        return interpretation;
        }



    }*/
}