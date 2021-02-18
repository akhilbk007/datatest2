package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.AlertsConfig;
import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.model.SmsTemplate;
import com.alivecore.service.data.db.repo.AlertsConfigRepo;
import com.alivecore.service.data.db.repo.EcgHistoryRepo;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import com.alivecore.service.data.db.repo.SmsTemplateRepo;
import com.alivecore.service.data.dto.DeviceInfoDto;
import com.alivecore.service.data.dto.PatientDto;
import com.alivecore.service.util.definition.NotificationEvent;
import com.alivecore.service.util.definition.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Map;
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
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AlertsConfigRepo alertsConfigRepo;

    @Autowired
    private DeviceInfoService deviceInfoService;

    @Value("${alivecor.email.opsteam}")
    private String opsTeam;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }


    @Transactional
    public EcgHistory saveEcgHistory(Map<String, String> request) throws IOException {

        String patientId = request.get("patientId");
        String recordingId = request.get("recordingId");
        logger.info("NewRecording Ecg has been triggered:");

        boolean isAlertNeeded = false;

        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

        Optional<PatientConnection> optionalPatientConnection = patientConnectionRepo.findByPatientId(patientId);
        if (optionalPatientConnection.isPresent()) {
            PatientConnection patientConnection = optionalPatientConnection.get();
            int ecgConsumed = patientConnection.getEcgConsumed() + 1;
            int ecgLeft = patientConnection.getEcgLeft() - 1;
            if (ecgLeft <= alertsConfigList.get(0).getNoEcgLeft()) {
                isAlertNeeded = true;
            }
            patientConnection.setEcgConsumed(ecgConsumed);
            patientConnection.setEcgLeft(ecgLeft);
            patientConnectionRepo.save(patientConnection);
        } /*else {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "PatientId not found");
        }*/

//        Ecg ecg = new Ecg();
//        ecg.setPatientId(patientId);
//        ecg.setDuration(3000);
//        ecg.setHeartRate(60);
//        ecg.setNote("Drank coffee, having palpitations");
//        ecg.setAlgorithmDetermination("normal");
//        ecg.setData("raw");
//        ecg.setRecordedAt("2008-09-15T15:53:00+05:00");

        EcgHistory ecgHistory = new EcgHistory();

        DeviceInfoDto deviceInfoDto = deviceInfoService.getDeviceInfoDto(recordingId);

        if (deviceInfoDto != null) {
            ecgHistory.setDeviceSerial(deviceInfoDto.getSerialNumber());
        }
        ecgHistory.setTimestamp(clock.millis());
        ecgHistory.setPatientId(patientId);
        ecgHistory.setRecordingId(recordingId);

        Optional<PatientConnection> patientConnection = patientConnectionRepo.findByPatientId(patientId);
        if (patientConnection.isPresent()) {
            ConnectionPlan connectionPlan = patientConnection.get().getPlan();
            if (connectionPlan != null) {
                ecgHistory.setPlan(connectionPlan);
            }
        }
        ecgHistoryRepo.save(ecgHistory);

        logger.info("In EcgHistoryService saving Ecg History" + ecgHistory);
        // return ecgHistory;

        PatientDto patientDto = patientService.getPatient(patientId);
        String ccEmail = null;

        //patientDto.setMobileNo("+918527809821");

        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());

        if (smsTemplate != null) {
            String message = smsTemplate.getTemplate().replace("__name__",
                patientDto.getFirstName() + " " + patientDto.getLastName());

            logger.info("before message--->{}", message);

            message = Utils.encodeMessage(message);
            logger.info("after message--->{}", message);

            smsService.sendSms(smsTemplate.getTemplateId(), message,
                Utils.getTenDigitMobileNo(patientDto.getMobileNo()));

        }

        //return ecgHistory;

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate = emailTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());
        String template = emailTemplate.getTemplate();

        if (template != null) {
            String message = emailTemplate.getTemplate().replace("__name__",
                patientDto.getFirstName() + " " + patientDto.getLastName());

            String recieverMail = patientDto.getEmail();
//            String subject = "New Recording of ECG";

            MandrillMessage mandrillMessage = new MandrillMessage();
            mandrillMessage.setHtml(message);

            emailService.sendEmailExample(recieverMail, ccEmail, mandrillMessage, NotificationEvent.NEW_RECORDING.getMailSubject());
            emailService.sendEmailExample(opsTeam, ccEmail, mandrillMessage, NotificationEvent.NEW_RECORDING.getMailSubject());
        }

        if (isAlertNeeded) {
            SmsTemplate alertSmsTemplate = smsTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());

            if (alertSmsTemplate != null) {
                String alertMessage = alertSmsTemplate.getTemplate().replace("__name__",
                    patientDto.getFirstName() + " " + patientDto.getLastName());

                logger.info("Alert message before--->{}", alertMessage);
                alertMessage = Utils.encodeMessage(alertMessage);
                logger.info("Alert message After--->{}", alertMessage);

                smsService.sendSms(smsTemplate.getTemplateId(), alertMessage,
                    Utils.getTenDigitMobileNo(patientDto.getMobileNo()));
            }

            EmailTemplate alertEmailTemplate = emailTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());

            if (alertEmailTemplate != null) {
                String message = alertEmailTemplate.getTemplate().replace("__name__", patientDto.getFirstName() + " "
                    + patientDto.getLastName());
//                String subject = "Subscription Expire Alert";
                MandrillMessage mandrillMessage = new MandrillMessage();
                mandrillMessage.setHtml(message);
                emailService.sendEmailExample(patientDto.getEmail(), ccEmail, mandrillMessage, NotificationEvent.ALERT.getMailSubject());
                logger.info("Ops team emails --->", opsTeam);
                emailService.sendEmailExample(opsTeam, ccEmail, mandrillMessage, NotificationEvent.ALERT.getMailSubject());
            }
        }
        return ecgHistory;
    }
}