package com.alivecor.data.service;

import com.alivecor.data.db.model.EcgHistory;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.Interpretation;
import com.alivecor.data.db.model.InterpretationEvent;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.data.db.model.Practice;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.InterpretationEventRepo;
import com.alivecor.data.db.repo.InterpretationRepo;
import com.alivecor.data.db.repo.NotificationLogsRepo;
import com.alivecor.data.db.repo.PatientProfileRepo;
import com.alivecor.data.db.repo.SmsTemplateRepo;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.Notification;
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
import java.util.Date;
import java.util.List;
import java.util.Map;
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
    private SmsTemplateRepo smsTemplateRepo;

    @Autowired
    private SmsService smsService;

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    @Value("${alivecor.ops.emailids}")
    private String opsTeam;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    @Autowired
    private InterpretationEventRepo interpretationEventRepo;

    @Autowired
    private NotificationLogsRepo notificationLogsRepo;


    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

    /**
     * Save interpretation details and
     * Send sms and email based on interpretation
     *
     * @param request
     * @throws IOException
     */

    @Transactional
    public void saveInterpretation(Map<String, String> request) throws IOException {
        Utils utils = new Utils();

        try {

            String recordingId = request.get("recordingId");
            String remarks = request.get("remarks");
            String patientId = request.get("patientId");

            if (recordingId != null && remarks != null && patientId != null) {

                logger.info("Inside saveInterpretation()" + recordingId + "  " + remarks);

                Optional<EcgHistory> ecgHistory = ecgHistoryRepo.findByRecordingId(recordingId);

                if (ecgHistory.isPresent()) {
                    logger.info("Id of the ecg is recieved" + ecgHistory);
                    Interpretation interpretation = new Interpretation();
                    interpretation.setHistory(ecgHistory.get());
                    interpretation.setCreationDate(new Date());
                    interpretation.setRemarks(remarks);
                    logger.info("Interpretation " + interpretation);

                    try {
                        interpretationRepo.save(interpretation);
                    } catch (DataIntegrityViolationException e) {
                        throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                            "database constraint violation", "database constraint violation in " +
                            "saving interpretation");
                    }

                    logger.info("New Interpretation Saved " + interpretation);

                    Optional<PatientProfile> patient = patientProfileRepo.findByPatientId(patientId);
                    PatientProfile patientProfile = null;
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
                    if (patientProfile != null) {
                        String eventCode = findInterpretationEventCode(remarks);

                        if (eventCode != null) {

                            /*
                             * Fetch patient data and set it in variables for further use
                             */

                            String mobileNo = patientProfile.getPhone();
                            String email = patientProfile.getEmail();
                            String firstName = patientProfile.getFirstName() != null ? patientProfile.getFirstName() : "";
                            String lastName = patientProfile.getLastName() != null ? patientProfile.getLastName() : "";
                            String patientFullName = firstName + " " + lastName;
                            Practice practice = patientProfile.getPractice();

                            if (practice != null) {
                                String helplineNumber = practice.getHelplineNumber();
                                String emergencyNumber = practice.getEmergencyNumber();

                                /**
                                 * Send sms and email for interpretation of ecg
                                 */
                                if (email != null && patientProfile.getIsEmail()) {
                                    EmailTemplate emailTemplate = emailTemplateRepo.findByCode(eventCode);
                                    String emailTempFile = emailTemplate != null && emailTemplate.getTemplate() != null
                                        && emailTemplate.getTemplate().endsWith(".html") ? emailTemplate.getTemplate() : null;
                                    String subject = emailTemplate != null && emailTemplate.getSubject() != null ? emailTemplate.getSubject()
                                        : null;

                                    if (emailTempFile != null && subject != null) {
                                        String content = Utils.readFile("emailTemplate/" + emailTempFile);
                                        String message = content.replace("__name__", patientFullName).
                                            replace("__helplineNumber__", helplineNumber).
                                            replace("__emergencyNumber__", emergencyNumber)
                                            .replace("__ref__", interpretation.getHistory().getRefNo());
                                        String ccEmail = null;
                                        String bccEmail = null;

                                        MandrillMessage mandrillMessage = new MandrillMessage();
                                        mandrillMessage.setHtml(message);
                                        String emailStatus = emailService.sendEmail(email, ccEmail, bccEmail, mandrillMessage, subject);
                                        logger.info("Patient profile object before saving into notification logs --{}", patientProfile);
                                        logger.info("Recording id of patient --{}", recordingId);
                                        logger.info("Email status --{}", emailStatus);
                                        utils.notificationLogs(patientProfile, recordingId, emailStatus,
                                            Notification.EMAIL,
                                            notificationLogsRepo);
                                        if (isEnableForOps) {
                                            String status = emailService.sendEmail(opsTeam, ccEmail, bccEmail, mandrillMessage, subject);
                                            utils.notificationLogs(patientProfile, recordingId, status,
                                                Notification.EMAIL, notificationLogsRepo);

                                        }
                                    }
                                }

                                if (patientProfile.getPhone() != null && patientProfile.getIsSms()) {
                                    SmsTemplate smsTemplate = smsTemplateRepo.findByCode(eventCode);
                                    String templateSms = smsTemplate != null ? smsTemplate.getTemplate() : null;
                                    if (templateSms != null) {
                                        String smsMessage = smsTemplate.getTemplate().
                                            replace("__name__", patientFullName).
                                            replace("__helplineNumber__", helplineNumber).
                                            replace("__emergencyNumber__", emergencyNumber);
                                        String smsStatus = smsService.sendSms(smsTemplate.getTemplateId(), smsMessage, mobileNo);
                                        utils.notificationLogs(patientProfile, recordingId, smsStatus,
                                            Notification.SMS, notificationLogsRepo);
                                    }
                                }
                            } else {
                                logger.error("Not any practice associated with patient");
                                throw new AlivecorException(AlivecorException.Reason.BadRequest, "Not any practice associated with patient",
                                    "Not any practice associated with patient");
                            }
                        }
                    }
                } else {
                    logger.warn("RecordingId ---> {} not found in ECG History", recordingId);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AlivecorException(e.getMessage());
        }
    }

    private String findInterpretationEventCode(String remarks) {

        List<InterpretationEvent> interpretationEventList = findAllInterpretationEvents();
        for (InterpretationEvent interpretationEvent : interpretationEventList) {
            if (remarks.toLowerCase().contains(interpretationEvent.getShortValue())) {
                return interpretationEvent.getCode();
            }
        }
        return null;
    }

    //TODO : Apply caching
    private List<InterpretationEvent> findAllInterpretationEvents() {
        return interpretationEventRepo.findAll();
    }
}