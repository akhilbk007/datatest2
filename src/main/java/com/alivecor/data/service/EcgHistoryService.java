package com.alivecor.data.service;

import com.alivecor.data.db.model.*;
import com.alivecor.data.db.repo.*;
import com.alivecor.data.dto.DeviceInfoDto;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.Constants;
import com.alivecor.utils.Notification;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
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
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AlertsConfigRepo alertsConfigRepo;

    @Autowired
    private DeviceInfoService deviceInfoService;

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    @Value("${alivecor.ops.emailids}")
    private String opsTeamEmails;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    @Autowired
    private NotificationLogsRepo notificationLogsRepo;

    @Value("${template.helpline}")
    private String helplineNumber;

    @Value("${template.emergency}")
    private String emergencyNumber;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }

    /**
     * Save ECG details in daffodil DB and
     * Send sms and email whenever new recording webhook has been triggered
     *
     * @param request
     * @throws IOException
     */
    @Transactional
    public void saveEcgHistory(Map<String, String> request) throws IOException {
        Utils utils = new Utils();
        //  MandrillMessageStatus messageStatusReport = null;
        String patientId = request.get("patientId");
        String recordingId = request.get("recordingId");

        if (patientId != null && recordingId != null) {
            logger.info("NewRecording Ecg has been triggered: ---> {}", patientId);

            boolean isAlertNeeded = false;
            String ccEmail = null;
            List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

            Optional<PatientConnection> patientConnection = patientConnectionRepo.findByPatientIdAndStatus(patientId,
                    PlanStatus.Active);
            if (patientConnection.isPresent()) {
                int ecgConsumed = patientConnection.get().getEcgConsumed() + 1;
                int ecgLeft = patientConnection.get().getEcgLeft() - 1;
                if (ecgLeft <= alertsConfigList.get(0).getNoEcgLeft()) {
                    isAlertNeeded = true;
                }
                patientConnection.get().setEcgConsumed(ecgConsumed);
                patientConnection.get().setEcgLeft(ecgLeft);
                try {
                    patientConnectionRepo.save(patientConnection.get());
                } catch (DataIntegrityViolationException e) {
                    throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                            "database constraint violation", "database constraint violation in saving patientConnection");
                }
                DeviceInfoDto deviceInfoDto = deviceInfoService.getDeviceInfoDto(recordingId);
                EcgHistory ecgHistory = new EcgHistory();

               if (deviceInfoDto != null) {
                    ecgHistory.setDeviceSerial(deviceInfoDto.getSerialNumber());
                }
               // ecgHistory.setDeviceSerial("test-device12");
                Date date = new Date();
                ecgHistory.setCreationDate(date);
                ecgHistory.setPatientId(patientId);
                ecgHistory.setRecordingId(recordingId);
                ecgHistory.setPatientConnection(patientConnection.get());
                logger.info("Ecg has values has been set");

                ConnectionPlan connectionPlan = patientConnection.get().getPlan();
                if (connectionPlan != null) {
                    ecgHistory.setPlan(connectionPlan);
                }
                SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmmss");
                ecgHistory.setRefNo(sdf.format(date));

                logger.info("In EcgHistoryService saving Ecg History" + ecgHistory);

                try {
                    ecgHistoryRepo.save(ecgHistory);
                } catch (DataIntegrityViolationException e) {
                    throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                            "database constraint violation", "database constraint violation in saving ecgHistory");
                }

                Optional<PatientProfile> patient = patientProfileRepo.findByPatientId(patientId);
                PatientProfile patientProfile;
                if (patient.isPresent()) {
                    logger.info("Patient present");
                    patientProfile = patient.get();
                } else {
                    logger.info("Patient not present");
                    PatientDto patientDto = patientService.getPatient(patientId);
                    patientProfile = new PatientProfile();
                    patientProfile.setPatientId(patientDto.getPatientId());
                    patientProfile.setMrn(patientDto.getMrn());
                    patientProfile.setDob(patientDto.getDob());
                    patientProfile.setEmail(patientDto.getEmail());
                    patientProfile.setPhone(patientDto.getMobileNo());
                    patientProfile.setFirstName(patientDto.getFirstName());
                    patientProfile.setLastName(patientDto.getLastName());
                    patientProfile.setSex(patientDto.getSex());
                    patientProfile.setIsEmail(true);
                    patientProfile.setIsSms(true);
                    patientProfileRepo.save(patientProfile);
                }
                patientConnection.get().setPatientProfile(patientProfile);
                patientConnectionRepo.save(patientConnection.get());

                /**
                 * Send sms and email for acknowledgement of ecg
                 */
                if (patientProfile != null) {
                    /**
                     * Fetch patient data and set it in variables for further use
                     */

                    String mobileNo = patientProfile.getPhone();
                    String email = patientProfile.getEmail();
                    String firstName = patientProfile.getFirstName() != null ? patientProfile.getFirstName() : "";
                    String lastName = patientProfile.getLastName() != null ? patientProfile.getLastName() : "";
                    String patientFullName = firstName + " " + lastName;
                    String newRecordingCode = Constants.NEW_RECORDING_CODE;

                    if (mobileNo != null && patientProfile.getIsSms()) {
                        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(newRecordingCode);
                        if (smsTemplate != null) {
                            String message = smsTemplate.getTemplate()
                                    .replace("__name__", patientFullName)
                                    .replace("__helplineNumber__", helplineNumber)
                                    .replace("__emergencyNumber__", emergencyNumber);
                            String smsStatus = smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);
                            logger.info("Response of sms before saving into db--{}", smsStatus);
                            utils.notificationLogs(patientProfile, recordingId, smsStatus,
                                    Notification.SMS, notificationLogsRepo);

                        }
                    }
                    if (email != null && patientProfile.getIsEmail()) {
                        EmailTemplate emailTemplate = emailTemplateRepo.findByCode(newRecordingCode);
                        if (emailTemplate != null) {
                            String templateFile = emailTemplate.getTemplate() != null && emailTemplate.getTemplate()
                                    .endsWith(".html") ? emailTemplate.getTemplate() : null;
                            String subject = emailTemplate.getSubject() != null ? emailTemplate.getSubject() : null;

                            if (templateFile != null && subject != null) {
                                String content = Utils.readFile("emailTemplate/" + templateFile);
                                String message = content.replace("__name__", patientFullName)
                                        .replace("__helplineNumber__", helplineNumber)
                                        .replace("__emergencyNumber__", emergencyNumber)
                                        .replace("__ref__", ecgHistory.getRefNo());

                                MandrillMessage mandrillMessage = new MandrillMessage();
                                mandrillMessage.setHtml(message);
                                String emailStatus = emailService.sendEmail(email, ccEmail, mandrillMessage, subject);
                                logger.info("Status of Email before saving into db ---{}", emailStatus);
                                utils.notificationLogs(patientProfile, recordingId, emailStatus,
                                        Notification.EMAIL,
                                        notificationLogsRepo);
                                if (isEnableForOps) {
                                    emailService.sendEmail(opsTeamEmails, ccEmail, mandrillMessage, subject);
                                }
                            }
                        }
                    }
                    /**
                     * Need to send alerts on the bass of some conditions
                     */
                    if (isAlertNeeded) {
                        String alertCode = Constants.ALERT_CODE;
                        if (mobileNo != null && patientProfile.getIsSms()) {
                            SmsTemplate alertSmsTemplate = smsTemplateRepo.findByCode(alertCode);
                            if (mobileNo != null && alertSmsTemplate != null) {
                                String alertMessage = alertSmsTemplate.getTemplate()
                                        .replace("__name__", patientFullName)
                                        .replace("__helplineNumber__", helplineNumber)
                                        .replace("__emergencyNumber__", emergencyNumber);

                                String smsStatus = smsService.sendSms(alertSmsTemplate.getTemplateId(), alertMessage, mobileNo);
                                utils.notificationLogs(patientProfile, recordingId, smsStatus, Notification.SMS, notificationLogsRepo);

                            }
                        }

                        if (email != null && patientProfile.getIsEmail()) {
                            EmailTemplate alertEmailTemplate = emailTemplateRepo.findByCode(alertCode);
                            String templateFile = alertEmailTemplate != null && alertEmailTemplate.getTemplate() != null
                                    && alertEmailTemplate.getTemplate().endsWith(".html") ? alertEmailTemplate.getTemplate() : null;
                            String subject = alertEmailTemplate != null && alertEmailTemplate.getSubject() != null
                                    ? alertEmailTemplate.getSubject() : null;

                            if (templateFile != null && subject != null) {
                                String content = Utils.readFile("emailTemplate/" + templateFile);
                                String message = content.replace("__name__", patientFullName).
                                        replace("__helplineNumber__", helplineNumber).replace("__emergencyNumber__", emergencyNumber);

                                MandrillMessage mandrillMessage = new MandrillMessage();
                                mandrillMessage.setHtml(message);
                                String emailStatus = emailService.sendEmail(email, ccEmail, mandrillMessage, subject);
                                utils.notificationLogs(patientProfile, recordingId, emailStatus,
                                        Notification.EMAIL, notificationLogsRepo);
                                logger.info("Ops team emails --->{}", opsTeamEmails);
                                if (isEnableForOps) {
                                    String status = emailService.sendEmail(opsTeamEmails, ccEmail, mandrillMessage, subject);
                                    utils.notificationLogs(patientProfile, recordingId, status,
                                            Notification.EMAIL, notificationLogsRepo);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDeviceSerial() {
        List<EcgHistory> ecgHistoryList = ecgHistoryRepo.findAll();
        for (EcgHistory ecgHistory : ecgHistoryList) {
            if (ecgHistory.getDeviceSerial().contains("test-device")) {
                DeviceInfoDto deviceInfoDto = deviceInfoService.getDeviceInfoDto(ecgHistory.getRecordingId());
                if (deviceInfoDto != null) {
                    ecgHistory.setDeviceSerial(deviceInfoDto.getSerialNumber());
                    ecgHistoryRepo.save(ecgHistory);
                }
            }
        }
    }
}