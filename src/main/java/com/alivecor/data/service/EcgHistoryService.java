package com.alivecor.data.service;

import com.alivecor.data.db.model.AlertsConfig;
import com.alivecor.data.db.model.ConnectionPlan;
import com.alivecor.data.db.model.EcgHistory;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.AlertsConfigRepo;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.SmsTemplateRepo;
import com.alivecor.data.dto.DeviceInfoDto;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.NotificationEvent;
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
import java.time.Clock;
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
    private String opsTeamEmails;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }

    @Transactional
    public void saveEcgHistory(Map<String, String> request) throws IOException {

        String patientId = request.get("patientId");
        String recordingId = request.get("recordingId");

        if (patientId != null && recordingId != null) {

            logger.info("NewRecording Ecg has been triggered:");

            boolean isAlertNeeded = false;
            String ccEmail = null;

            List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

            Optional<PatientConnection> patientConnection = patientConnectionRepo.findByPatientIdAndStatus(patientId, PlanStatus.ACTIVE);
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
                        "database constraint violation", "database constraint violation in " +
                        "saving patientConnection");
                }
                DeviceInfoDto deviceInfoDto = deviceInfoService.getDeviceInfoDto(recordingId);
                EcgHistory ecgHistory = new EcgHistory();

                if (deviceInfoDto != null) {
                    ecgHistory.setDeviceSerial(deviceInfoDto.getSerialNumber());
                }
                //ecgHistory.setDeviceSerial("test-device");
                //ecgHistory.setTimestamp(clock.millis());
                ecgHistory.setCreationDate(new Date());
                ecgHistory.setPatientId(patientId);
                ecgHistory.setRecordingId(recordingId);
                ecgHistory.setPatientConnection(patientConnection.get());

                ConnectionPlan connectionPlan = patientConnection.get().getPlan();
                if (connectionPlan != null) {
                    ecgHistory.setPlan(connectionPlan);
                }
                logger.info("In EcgHistoryService saving Ecg History" + ecgHistory);

                try {
                    ecgHistoryRepo.save(ecgHistory);
                } catch (DataIntegrityViolationException e) {
                    throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                        "database constraint violation", "database constraint violation in " +
                        "saving ecgHistory");
                }

                PatientDto patientDto = patientService.getPatient(patientId);

                /**
                 * Send sms and email for acknowledgement of ecg
                 */
                if (patientDto != null) {

                    /**
                     * Fetch patient data and set it in variables for further use
                     */
                    String mobileNo = patientDto.getMobileNo() != null ? Utils.getTenDigitMobileNo(patientDto.getMobileNo()) :
                        patientDto.getMobileNo();
                    String email = patientDto.getEmail();
                    String firstName = patientDto.getFirstName() != null ? patientDto.getFirstName() : "";
                    String lastName = patientDto.getLastName() != null ? patientDto.getLastName() : "";
                    String patientFullName = firstName + " " + lastName;

                    if (mobileNo != null) {
                        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());
                        if (smsTemplate != null) {
                            String message = smsTemplate.getTemplate().replace("__name__", patientFullName);
                            smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);
                        }
                    }
                    if (email != null) {
                        EmailTemplate emailTemplate = emailTemplateRepo.findByCode(NotificationEvent.NEW_RECORDING.getCode());
                        String template = emailTemplate.getTemplate();
                        if (template != null) {
                            String message = emailTemplate.getTemplate().replace("__name__", patientFullName);
                            MandrillMessage mandrillMessage = new MandrillMessage();
                            mandrillMessage.setHtml(message);
                            emailService.sendEmailExample(email, ccEmail, mandrillMessage, NotificationEvent.NEW_RECORDING
                                .getMailSubject());
                            if (isEnableForOps) {
                                emailService.sendEmailExample(opsTeamEmails, ccEmail, mandrillMessage, NotificationEvent.
                                    NEW_RECORDING.getMailSubject());
                            }
                        }
                    }
                    /**
                     * Need to send alerts on the bass of some conditions
                     */
                    if (isAlertNeeded) {
                        if (mobileNo != null) {
                            SmsTemplate alertSmsTemplate = smsTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
                            if (mobileNo != null && alertSmsTemplate != null) {
                                String alertMessage = alertSmsTemplate.getTemplate().replace("__name__", patientFullName);
                                smsService.sendSms(alertSmsTemplate.getTemplateId(), alertMessage, mobileNo);
                            }
                        }

                        if (email != null) {
                            EmailTemplate alertEmailTemplate = emailTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
                            if (alertEmailTemplate != null) {
                                String message = alertEmailTemplate.getTemplate().replace("__name__", patientFullName);
                                MandrillMessage mandrillMessage = new MandrillMessage();
                                mandrillMessage.setHtml(message);
                                emailService.sendEmailExample(email, ccEmail, mandrillMessage, NotificationEvent.ALERT.
                                    getMailSubject());
                                logger.info("Ops team emails --->{}", opsTeamEmails);
                                if (isEnableForOps) {
                                    emailService.sendEmailExample(opsTeamEmails, ccEmail, mandrillMessage, NotificationEvent
                                        .ALERT.getMailSubject());

                                }
                            }
                        }
                    }
                }
            }
        }
    }
}