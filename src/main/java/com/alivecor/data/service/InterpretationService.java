package com.alivecor.data.service;

import com.alivecor.data.db.model.EcgHistory;
import com.alivecor.data.db.model.EmailTemplate;
import com.alivecor.data.db.model.Interpretation;
import com.alivecor.data.db.model.InterpretationEvent;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.data.db.model.SmsTemplate;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.EmailTemplateRepo;
import com.alivecor.data.db.repo.InterpretationEventRepo;
import com.alivecor.data.db.repo.InterpretationRepo;
import com.alivecor.data.db.repo.PatientProfileRepo;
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

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }


    /*Save interpretation details and
     * Send sms and email based on interpretation*/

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

                    Optional<PatientProfile> patient = patientProfileRepo.findByPatientId(patientId);
                    PatientProfile patientProfile = null;
                    if (patient.isPresent()) {
                        logger.info("Patient present");
                        patientProfile = patient.get();
                    } else {
                        logger.info("Patient not present");

                        PatientDto patientDto = patientService.getPatient(patientId);
                        //  PatientProfile patientProfile = OptionalpatientProfile.get();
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
                    // PatientDto patientDto = patientService.getPatient(patientId);
                    if (patientProfile != null) {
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

                        /*
                         * Fetch patient data and set it in variables for further use
                         */
                        String mobileNo = patientProfile.getPhone() != null ? Utils.getTenDigitMobileNo(patientProfile.getPhone()) :
                            patientProfile.getPhone();
                        String email = patientProfile.getEmail();
                        String firstName = patientProfile.getFirstName() != null ? patientProfile.getFirstName() : "";
                        String lastName = patientProfile.getLastName() != null ? patientProfile.getLastName() : "";
                        String patientFullName = firstName + " " + lastName;

                        if (email != null && patientProfile.getIsEmail()) {

                            EmailTemplate emailTemplate = emailTemplateRepo.findByCode(eventCode);

                            String template = emailTemplate != null ? emailTemplate.getTemplate() : null;

                            if (template != null) {
                                String message = emailTemplate.getTemplate().replace("__name__",
                                    patientFullName);
                                String ccEmail = null;

                                MandrillMessage mandrillMessage = new MandrillMessage();
                                mandrillMessage.setHtml(message);
                                emailService.sendEmail(email, ccEmail, mandrillMessage, mailSubject);
                                if (isEnableForOps) {
                                    emailService.sendEmail(opsTeam, ccEmail, mandrillMessage, mailSubject);
                                }
                            }
                        }

                        if (patientProfile.getPhone() != null && patientProfile.getIsSms()) {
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

    private String findInterpretationEventCode(String remarks) {

        List<InterpretationEvent> interpretationEventList = findAllInterpretationEvents();
        for (InterpretationEvent interpretationEvent : interpretationEventList) {
            if (remarks.toLowerCase().contains(interpretationEvent.getShortValue())) {
                return interpretationEvent.getCode();
            }
        }
        return null;
    }

    //TOD : Apply caching
    private List<InterpretationEvent> findAllInterpretationEvents() {
        return interpretationEventRepo.findAll();
    }
}