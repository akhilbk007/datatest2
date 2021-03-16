package com.alivecor.schedular;

import com.alivecor.data.db.model.AlertsConfig;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.AlertsConfigRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.SmsTemplateRepo;
import com.alivecor.data.service.EmailService;
import com.alivecor.data.service.SmsService;
import com.alivecor.utils.NotificationEvent;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Clock;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class NotificationSchedulerService {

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

    @Autowired
    private Clock clock;

    private Logger logger = LoggerFactory.getLogger(NotificationSchedulerService.class);

    private static long DAY_TO_MILLIS = 86400000L;

//    @PostConstruct
//    public void fetchPatientConnectionsAndAlert() throws IOException {
//
//        List<PatientConnection> patientConnections = patientConnectionRepo.findActivePatientConnections();
//        if (!CollectionUtils.isEmpty(patientConnections)) {
//
//            for (PatientConnection patientConnection : patientConnections) {
//                sendPlanExpiryAlertNotification(patientConnection);
//            }
//        }
//    }
//    private void sendPlanExpiryAlertNotification(PatientConnection patConnection) throws IOException {
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.HOUR_OF_DAY, 0);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        calendar.set(Calendar.MILLISECOND, 0);
//
//        long currentDayStartTime = calendar.getTimeInMillis();
//
//        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();
//
//        if (!CollectionUtils.isEmpty(alertsConfigList)) {
//
//            int noOfAlertDays = alertsConfigList.get(0).getNoDayLeft();
//
//            if (patConnection.getEndDate() <= currentDayStartTime + (noOfAlertDays - 1) * 86400000L) {
//
//                if (patConnection.getPatientProfile() != null) {
//
//                    String mobileNo = patConnection.getPatientProfile().getPhone() != null ? Utils.
//                        getTenDigitMobileNo(patConnection.getPatientProfile().getPhone()) :
//                        patConnection.getPatientProfile().getPhone();
//                    String email = patConnection.getPatientProfile().getEmail();
//                    String firstName = patConnection.getPatientProfile().getFirstName() != null ? patConnection.getPatientProfile().getFirstName() : "";
//                    String lastName = patConnection.getPatientProfile().getLastName() != null ? patConnection.getPatientProfile().getLastName() : "";
//                    String patientFullName = firstName + " " + lastName;
//                    String ccEmail = "";
//
//                    if (mobileNo != null) {
//                        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
//                        if (smsTemplate != null) {
//                            String message = smsTemplate.getTemplate().replace("__name__", patientFullName);
//                            //smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);
//                        }
//                    }
//                    if (email != null) {
//                        EmailTemplate emailTemplate = emailTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
//                        String template = emailTemplate.getTemplate();
//                        if (template != null) {
//                            String message = emailTemplate.getTemplate().replace("__name__", patientFullName);
//                            MandrillMessage mandrillMessage = new MandrillMessage();
//                            mandrillMessage.setHtml(message);
//                            emailService.sendEmailExample(email, ccEmail, mandrillMessage, NotificationEvent.ALERT
//                                .getMailSubject());
//                            if (isEnableForOps) {
//                                emailService.sendEmailExample(opsTeamEmails, ccEmail, mandrillMessage, NotificationEvent.
//                                    ALERT.getMailSubject());
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }

//    @PostConstruct
    public void fetchPatientConnectionsAndAlert() throws IOException {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long currentDayStartTime = calendar.getTimeInMillis();

        DateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss:SSS Z");

        Date date = new Date(clock.millis());

        logger.info("Scheduler running on ---> {}", dateFormat.format(date));

        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

        if (!CollectionUtils.isEmpty(alertsConfigList)) {

            List<String> patientIds = patientConnectionRepo.findPatientsWithQueuedPlans(currentDayStartTime + DAY_TO_MILLIS);

            logger.info("Patients with plan queued --> {}", patientIds.toString());

            int noOfAlertDays = alertsConfigList.get(0).getNoDayLeft();

            List<PatientConnection> patientConnections = patientConnectionRepo
                .findPatientsToSendAlerts(currentDayStartTime, currentDayStartTime + (noOfAlertDays - 1) * DAY_TO_MILLIS, patientIds,
                    patientIds.size(), PlanStatus.ACTIVE.getValue());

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

            String mobileNo = patConnection.getPatientProfile().getPhone() != null ? Utils.
                getTenDigitMobileNo(patConnection.getPatientProfile().getPhone()) :
                patConnection.getPatientProfile().getPhone();
            String email = patConnection.getPatientProfile().getEmail();
            String firstName = patConnection.getPatientProfile().getFirstName() != null ? patConnection.getPatientProfile().getFirstName() : "";
            String lastName = patConnection.getPatientProfile().getLastName() != null ? patConnection.getPatientProfile().getLastName() : "";
            String patientFullName = firstName + " " + lastName;
            String ccEmail = "";

            if (Boolean.TRUE.equals(patConnection.getPatientProfile().getIsSms())) {
                if (mobileNo != null) {
                    SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
                    if (smsTemplate != null) {
                        String message = smsTemplate.getTemplate().replace("__name__", patientFullName);
                        //smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);
                    }
                }
            }

            if (Boolean.TRUE.equals(patConnection.getPatientProfile().getIsEmail())) {
                if (email != null) {
                    EmailTemplate emailTemplate = emailTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
                    String template = emailTemplate.getTemplate();
                    if (template != null) {
                        String message = emailTemplate.getTemplate().replace("__name__", patientFullName);
                        MandrillMessage mandrillMessage = new MandrillMessage();
                        mandrillMessage.setHtml(message);
                        emailService.sendEmailExample(email, ccEmail, mandrillMessage, NotificationEvent.ALERT
                            .getMailSubject());
                        if (isEnableForOps) {
                            emailService.sendEmailExample(opsTeamEmails, ccEmail, mandrillMessage, NotificationEvent.
                                ALERT.getMailSubject());
                        }
                    }
                }
            }
        }
    }
}
