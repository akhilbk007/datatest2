package com.alivecor.data.service;

import com.alivecor.data.db.model.EcgHistory;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.Interpretation;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.InterpretationRepo;
import com.alivecor.data.db.repo.SmsTemplateRepo;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.NotificationEvent;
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
    private Clock clock;

    @Autowired
    private SmsTemplateRepo smsTemplateRepo;

    @Autowired
    private SmsService smsService;

    @Value("${alivecor.ops.emailids}")
    private String opsTeam;

    @Value("${alivecor.ops.isEnable}")
    private Boolean isEnableForOps;

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

    @Transactional
    public void saveInterpretation(Map<String, String> request) throws IOException {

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
                    //interpretation.setTimestamp(clock.millis());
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

                    PatientDto patientDto = patientService.getPatient(patientId);

                    if (patientDto != null) {
                        String eventCode = "";
                        String mailSubject = "";

                        if (remarks.toLowerCase().contains(NotificationEvent.NO_MAJOR_ANORMALITY.getShortValue()) ||
                            remarks.toLowerCase().contains(NotificationEvent.NO_MAJOR_ANORMALITY.getShortValueNew())) {
                            eventCode = NotificationEvent.NO_MAJOR_ANORMALITY.getCode();
                            mailSubject = NotificationEvent.NO_MAJOR_ANORMALITY.getMailSubject();

                        } else if (remarks.toLowerCase().contains(NotificationEvent.EMERGENCY_CARDIAC_CONSULTATION.getShortValue()) ||
                            remarks.toLowerCase().contains(NotificationEvent.EMERGENCY_CARDIAC_CONSULTATION.getShortValueNew())) {
                            eventCode = NotificationEvent.EMERGENCY_CARDIAC_CONSULTATION.getCode();
                            mailSubject = NotificationEvent.EMERGENCY_CARDIAC_CONSULTATION.getMailSubject();

                        } else if (remarks.toLowerCase().contains(NotificationEvent.MEET_YOUR_DOCTOR.getShortValue()) ||
                            remarks.toLowerCase().contains(NotificationEvent.MEET_YOUR_DOCTOR.getShortValueNew())) {
                            eventCode = NotificationEvent.MEET_YOUR_DOCTOR.getCode();
                            mailSubject = NotificationEvent.MEET_YOUR_DOCTOR.getMailSubject();
                        }

                        /**
                         * Fetch patient data and set it in variables for further use
                         */
                        String mobileNo = patientDto.getMobileNo() != null ? Utils.getTenDigitMobileNo(patientDto.getMobileNo()) :
                            patientDto.getMobileNo();
                        String email = patientDto.getEmail();
                        String firstName = patientDto.getFirstName() != null ? patientDto.getFirstName() : "";
                        String lastName = patientDto.getLastName() != null ? patientDto.getLastName() : "";
                        String patientFullName = firstName + " " + lastName;

                        if (email != null) {

                            EmailTemplate emailTemplate = emailTemplateRepo.findByCode(eventCode);

                            String template = emailTemplate != null ? emailTemplate.getTemplate() : null;

                            if (template != null) {
                                String message = emailTemplate.getTemplate().replace("__name__",
                                    patientFullName);
                                String ccEmail = null;

                                MandrillMessage mandrillMessage = new MandrillMessage();
                                mandrillMessage.setHtml(message);
                                emailService.sendEmailExample(email, ccEmail, mandrillMessage, mailSubject);
                                if (isEnableForOps) {
                                    emailService.sendEmailExample(opsTeam, ccEmail, mandrillMessage, mailSubject);
                                }
                            }
                        }

                        if (patientDto.getMobileNo() != null) {
                            SmsTemplate smsTemplate = smsTemplateRepo.findByCode(eventCode);
                            String templateSms = smsTemplate != null ? smsTemplate.getTemplate() : null;
                            if (templateSms != null) {
                                String smsMessage = smsTemplate.getTemplate().replace("__name__",
                                    patientFullName);
                                smsService.sendSms(smsTemplate.getTemplateId(), smsMessage,
                                    Utils.getTenDigitMobileNo(mobileNo));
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
}