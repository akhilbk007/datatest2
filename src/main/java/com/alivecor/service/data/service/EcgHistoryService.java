package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.*;
import com.alivecor.service.data.db.repo.*;
import com.alivecor.service.data.dto.DeviceInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.util.definition.NotificationEvent;
import com.alivecor.service.util.definition.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Map;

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

    @Value("${alivecor.ops.emailids}")
    private String opsTeam;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }

    @Transactional
    public void saveEcgHistory(Map<String, String> request) throws IOException {

        String patientId = request.get("patientId");
        String recordingId = request.get("recordingId");
        logger.info("NewRecording Ecg has been triggered:");

        boolean isAlertNeeded = false;
        String ccEmail = null;

        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

        List<PatientConnection> patientConnections = patientConnectionRepo.findByPatientId(patientId);
        if (!patientConnections.isEmpty() && patientConnections.size() > 0) {
            PatientConnection patientConnection = patientConnections.get(0);
            int ecgConsumed = patientConnection.getEcgConsumed() + 1;
            int ecgLeft = patientConnection.getEcgLeft() - 1;
            if (ecgLeft <= alertsConfigList.get(0).getNoEcgLeft()) {
                isAlertNeeded = true;
            }
            patientConnection.setEcgConsumed(ecgConsumed);
            patientConnection.setEcgLeft(ecgLeft);
            patientConnectionRepo.save(patientConnection);

            DeviceInfoDto deviceInfoDto = deviceInfoService.getDeviceInfoDto(recordingId);
//        if (deviceInfoDto != null) {
//            ecgHistory.setDeviceSerial(deviceInfoDto.getSerialNumber());
//        }
            EcgHistory ecgHistory = new EcgHistory();
            ecgHistory.setDeviceSerial("test-device");
            ecgHistory.setTimestamp(clock.millis());
            ecgHistory.setPatientId(patientId);
            ecgHistory.setRecordingId(recordingId);

            ConnectionPlan connectionPlan = patientConnection.getPlan();
            if (connectionPlan != null) {
                ecgHistory.setPlan(connectionPlan);
            }
            logger.info("In EcgHistoryService saving Ecg History" + ecgHistory);
            ecgHistoryRepo.save(ecgHistory);

            PatientDto patientDto = patientService.getPatient(patientId);

            if (patientDto != null) {
                SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());
                if (patientDto.getMobileNo() != null) {
                    if (smsTemplate != null) {
                        String message = smsTemplate.getTemplate().replace("__name__",
                                patientDto.getFirstName() + " " + patientDto.getLastName());

                        logger.info("before message--->{}", message);
                        message = Utils.encodeMessage(message);
                        logger.info("after message--->{}", message);

                        smsService.sendSms(smsTemplate.getTemplateId(), message,
                                Utils.getTenDigitMobileNo(patientDto.getMobileNo()));
                    }
                }
                if (patientDto.getEmail() != null) {
                    EmailTemplate emailTemplate = emailTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());
                    String template = emailTemplate.getTemplate();

                    if (patientDto.getEmail() != null) {
                        if (template != null) {
                            String message = emailTemplate.getTemplate().replace("__name__",
                                    patientDto.getFirstName() + " " + patientDto.getLastName());

                            String recieverMail = patientDto.getEmail();
                            MandrillMessage mandrillMessage = new MandrillMessage();
                            mandrillMessage.setHtml(message);

                            emailService.sendEmailExample(recieverMail, ccEmail, mandrillMessage, NotificationEvent.NEW_RECORDING.getMailSubject());
                            if (isEnableForOps) {
                                emailService.sendEmailExample(opsTeam, ccEmail, mandrillMessage, NotificationEvent.NEW_RECORDING.getMailSubject());
                            }
                        }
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
                            MandrillMessage mandrillMessage = new MandrillMessage();
                            mandrillMessage.setHtml(message);
                            emailService.sendEmailExample(patientDto.getEmail(), ccEmail, mandrillMessage, NotificationEvent.ALERT.getMailSubject());
                            logger.info("Ops team emails --->", opsTeam);
                            if (isEnableForOps) {
                                emailService.sendEmailExample(opsTeam, ccEmail, mandrillMessage, NotificationEvent.ALERT.getMailSubject());
                            }
                        }
                    }
                }
            }
        }
    }
}