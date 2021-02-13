package com.alivecore.service.data.service;

import com.alivecore.service.data.db.dto.Ecg;
import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.model.SmsTemplate;
import com.alivecore.service.data.db.repo.EcgHistoryRepo;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import com.alivecore.service.data.db.repo.SmsTemplateRepo;
import com.alivecore.service.data.dto.PatientDto;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Service
public class EcgHistoryService {
    Logger logger = LoggerFactory.getLogger(EcgHistoryService.class);

    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    @Autowired
    private SmsTemplateRepo smsTemplateRepo;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Autowired
    private Clock clock;

    @Autowired
    private PatientService patientService;

    @Autowired
    private EmailService emailService;



    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }


    public EcgHistory saveEcgHistory(String patientId) {

        logger.info("NewRecording Ecg has been triggered:");

        Optional<PatientConnection> optionalPatientConnection = patientConnectionRepo.findByPatientId(patientId);
        if (optionalPatientConnection.isPresent()) {
            PatientConnection patientConnection = optionalPatientConnection.get();
            int ecgConsumed = patientConnection.getEcgConsumed() + 1;
            int ecgLeft = patientConnection.getEcgLeft() - 1;
            patientConnection.setEcgConsumed(ecgConsumed);
            patientConnection.setEcgLeft(ecgLeft);
            patientConnectionRepo.save(patientConnection);
        } /*else {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "PatientId not found");
        }*/

        Ecg ecg = new Ecg();
        ecg.setPatientId(patientId);
        ecg.setDuration(3000);
        ecg.setHeartRate(60);
        ecg.setNote("Drank coffee, having palpitations");
        ecg.setAlgorithmDetermination("normal");
        ecg.setData("raw");
        ecg.setRecordedAt("2008-09-15T15:53:00+05:00");

        EcgHistory ecgHistory = new EcgHistory();
        ecgHistory.setDeviceSerial("Device612");
        ecgHistory.setTimestamp(clock.millis());
        ecgHistory.setPatientId(ecg.getPatientId());

        ecgHistoryRepo.save(ecgHistory);
        logger.info("In EcgHistoryService saving Ecg History" +ecgHistory);
        // return ecgHistory;


        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate = emailTemplateRepo.findById(1L);
        String template = emailTemplate.getTemplate();

        PatientDto patientDto = patientService.getPatient(patientId);
        String recieverMail = patientDto.getEmail();
        String subject = "New Recording of ECG";

        MandrillMessage message = new MandrillMessage();
        message.setHtml(template);

        emailService.sendEmailExample(recieverMail,message,subject);


         /*   SmsTemplate smsTemplate = new SmsTemplate();
           SmsTemplate sms_Template = smsTemplateRepo.findById(smsTemplate.getId());
           String smstemplate = smsTemplate.getTemplate();*/


//        EcgHistoryService ecgHistoryService = null;
//        ecgHistoryService.newRecordingEmailNotification();
//        ecgHistoryService.newRecordingSMSNotification();
//        return ecg_History;

        return ecgHistory;


    }
}