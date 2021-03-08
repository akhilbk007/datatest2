package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.AlertsConfig;
import com.alivecor.service.data.db.model.EmailTemplate;
import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.SmsTemplate;
import com.alivecor.service.data.db.repo.AlertsConfigRepo;
import com.alivecor.service.data.db.repo.EmailTemplateRepo;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.SmsTemplateRepo;
import com.alivecor.service.util.definition.NotificationEvent;
import com.alivecor.service.util.definition.Utils;
import com.microtripit.mandrillapp.lutung.view.MandrillMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.Calendar;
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

    private void sendPlanExpiryAlertNotification(PatientConnection patientConnection) throws IOException {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        long currentDayStartTime = calendar.getTimeInMillis();

        List<AlertsConfig> alertsConfigList = alertsConfigRepo.findAll();

        if (!CollectionUtils.isEmpty(alertsConfigList)) {

            int noOfAlertDays = alertsConfigList.get(0).getNoDayLeft();

            if (patientConnection.getEndDate() <= currentDayStartTime + (noOfAlertDays - 1) * 86400000L) {

                if (patientConnection.getPatientProfile() != null) {

                    String mobileNo = patientConnection.getPatientProfile().getPhone() != null ? Utils.getTenDigitMobileNo(patientConnection.getPatientProfile().getPhone()) :
                        patientConnection.getPatientProfile().getPhone();
                    String email = patientConnection.getPatientProfile().getEmail();
                    String firstName = patientConnection.getPatientProfile().getFirstName() != null ? patientConnection.getPatientProfile().getFirstName() : "";
                    String lastName = patientConnection.getPatientProfile().getLastName() != null ? patientConnection.getPatientProfile().getLastName() : "";
                    String patientFullName = firstName + " " + lastName;
                    String ccEmail = "";

                    if (mobileNo != null) {
                        SmsTemplate smsTemplate = smsTemplateRepo.findByCode(NotificationEvent.ALERT.getCode());
                        if (smsTemplate != null) {
                            String message = smsTemplate.getTemplate().replace("__name__", patientFullName);
                            //smsService.sendSms(smsTemplate.getTemplateId(), message, mobileNo);
                        }
                    }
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

    @PostConstruct
    public void fetchPatientConnectionsAndAlert() throws IOException {

        List<PatientConnection> patientConnections = patientConnectionRepo.findActivePatientConnections();
        if (!CollectionUtils.isEmpty(patientConnections)) {

            for (PatientConnection patientConnection : patientConnections) {
                sendPlanExpiryAlertNotification(patientConnection);
            }
        }
    }
}
