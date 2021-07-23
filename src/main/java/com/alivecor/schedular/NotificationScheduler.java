package com.alivecor.schedular;

import com.alivecor.data.db.model.AlertsConfig;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.Practice;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.AlertsConfigRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.SmsTemplateRepo;
import com.alivecor.data.service.EmailService;
import com.alivecor.data.service.SmsService;
import com.alivecor.utils.Constants;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class NotificationScheduler {

    @Autowired
    private AlertsConfigRepo alertsConfigRepo;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private SmsTemplateRepo smsTemplateRepo;

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    @Autowired
    private SmsService smsService;

    @Autowired
    private EmailService emailService;

    @Value("${alivecor.ops.emailids}")
    private String opsTeamEmails;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    private Logger logger = LoggerFactory.getLogger(NotificationScheduler.class);

    @Scheduled(cron = "0 30 20 * * ?", zone = "Asia/Kolkata")
    public void fetchPatientConnectionsAndAlert() throws IOException {

        Date currentDayStartTime = Utils.getDayStartTime(new Date(), 0);

        DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss:SSS Z");

        Date date = new Date();

        logger.info("Scheduler running on ---> {}", dateFormat.format(date));

        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

        if (!CollectionUtils.isEmpty(alertsConfigList)) {

            List<String> patientIds = patientConnectionRepo.findPatientsWithQueuedPlans(Utils.getDayStartTime(currentDayStartTime, 1));

            logger.info("Patients with plan queued --> {}", patientIds.toString());

            int noOfAlertDays = alertsConfigList.get(0).getNoDayLeft();

            logger.info("From Date ---> {}", currentDayStartTime);
            logger.info("To Date ---> {}", Utils.getDayStartTime(currentDayStartTime, noOfAlertDays - 1));

            List<PatientConnection> patientConnections = patientConnectionRepo
                .findPatientsToSendAlerts(currentDayStartTime, Utils.getDayStartTime(currentDayStartTime, noOfAlertDays), patientIds,
                    patientIds.size(), PlanStatus.Active);

            logger.info("Patients to send Alerts --> {}", patientConnections);

            if (!CollectionUtils.isEmpty(patientConnections)) {
                for (PatientConnection patientConnection : patientConnections) {
                    sendPlanExpiryAlertNotification(patientConnection);
                }
            }
        }
    }

    private void sendPlanExpiryAlertNotification(PatientConnection patConnection) throws IOException {

        if (patConnection.getPatientProfile() != null) {

            String mobileNo = patConnection.getPatientProfile().getPhone();
            String email = patConnection.getPatientProfile().getEmail();
            String firstName = patConnection.getPatientProfile().getFirstName() != null ? patConnection.getPatientProfile().getFirstName() : "";
            String lastName = patConnection.getPatientProfile().getLastName() != null ? patConnection.getPatientProfile().getLastName() : "";
            String patientFullName = firstName + " " + lastName;
            String ccEmail = "";
            String bccEmail = null;
            String alertCode = Constants.ALERT_CODE;
            Practice practice = patConnection.getPatientProfile().getPractice();

            if (practice != null) {
                String helplineNumber = practice.getHelplineNumber();
                String emergencyNumber = practice.getEmergencyNumber();

                /**
                 * Send sms and email to alert him/her that plan is about to end
                 */
                if (Boolean.TRUE.equals(patConnection.getPatientProfile().getIsSms())) {
                    if (mobileNo != null) {
                        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(alertCode);
                        if (smsTemplate != null) {
                            String message = smsTemplate.getTemplate().replace("__name__", patientFullName).
                                replace("__helplineNumber__", helplineNumber).
                                replace("__emergencyNumber__", emergencyNumber);
                            smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);

                        }
                    }
                }

                if (Boolean.TRUE.equals(patConnection.getPatientProfile().getIsEmail())) {
                    if (email != null) {
                        EmailTemplate emailTemplate = emailTemplateRepo.findByCode(alertCode);
                        String templateFile = emailTemplate != null && emailTemplate.getTemplate() != null
                            && emailTemplate.getTemplate().endsWith(".html") ? emailTemplate.getTemplate() : null;
                        String subject = emailTemplate != null && emailTemplate.getSubject() != null ? emailTemplate.getSubject()
                            : null;

                        if (templateFile != null && subject != null) {
                            String content = Utils.readFile("emailTemplate/" + templateFile);
                            String message = content.replace("__name__", patientFullName).
                                replace("__helplineNumber__", helplineNumber).
                                replace("__emergencyNumber__", emergencyNumber);

                            MandrillMessage mandrillMessage = new MandrillMessage();
                            mandrillMessage.setHtml(message);
                            emailService.sendEmail(email, ccEmail, bccEmail, mandrillMessage, subject);
                            if (isEnableForOps) {
                                emailService.sendEmail(opsTeamEmails, ccEmail, bccEmail, mandrillMessage, subject);
                            }
                        }
                    }
                }
            } else {
                logger.error("Not any practice associated with patient");
            }
        }
    }
}
