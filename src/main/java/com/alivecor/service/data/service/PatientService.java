package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.ConnectionPlan;
import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientProfile;
import com.alivecor.service.data.db.repo.ConnectionPlanRepo;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.PatientProfileRepo;
import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.data.dto.request.CreatePatientRequest;
import com.alivecor.service.data.dto.request.DisconnectPatient;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.remoteclient.GetClient;
import com.alivecor.service.remoteclient.MedantaGetClient;
import com.alivecor.service.remoteclient.PostClient;
import com.alivecor.service.util.definition.KproPatient;
import com.alivecor.service.util.definition.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class PatientService {
    @Autowired
    private GetClient getClient;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private PostClient postClient;

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    private Logger logger = LoggerFactory.getLogger(PatientService.class);

    public PatientDto getPatient(String patientId) {
    /* PatientDto patientDto = new PatientDto();
        patientDto.setPatientId("test-1");
        patientDto.setSex(0);
        patientDto.setMobileNo("9500608917");
        patientDto.setPlanId("MED-001");
        patientDto.setPatientId(patientId);
        patientDto.setEmail("gayathri.rajan@unthinkable.co");
        patientDto.setFirstName("Gayathri");
        patientDto.setLastName("Rajan");
        patientDto.setMrn("test-001");
        return patientDto;*/
        return getClient.getPatient(patientId);
    }

    @Autowired
    private MedantaGetClient medantaGetClient;

    public MedantaPatientInfoDto searchMedantaPatient(String patientUHID) {
        return medantaGetClient.getPatient(patientUHID);
    }

    public PatientResource fetchPatient(String mrn) {
        return patientConnectionRepo.fetchPatient(mrn);
    }

    @Transactional
    public void disconnectPatient(DisconnectPatient disconnectPatient) {
        String uhid = disconnectPatient.getUhid();
        KproPatient action = disconnectPatient.getAction();
        logger.info("PatientUhid --{}", uhid);
        PatientProfile patientProfile = patientProfileRepo.findByMrn(uhid);
        if (patientProfile != null) {
            logger.info("PatientProfile --{}", patientProfile);
            if (action.equals(KproPatient.DEACTIVATE)) {
                postClient.disconnectPatient(patientProfile.getPatientId());
                List<PatientConnection> patientConnection = patientConnectionRepo.findByPatientProfileAndStatus(
                        patientProfile, PlanStatus.ACTIVE);
                if (!patientConnection.isEmpty() && patientConnection.size() > 0) {
                    PatientConnection patientConnection1 = patientConnection.get(0);
                    if (patientConnection1 != null) {
                        patientConnection1.setStatus(PlanStatus.EXPIRED);
                        patientConnection1.setConnectionStatus(false);
                        patientConnectionRepo.save(patientConnection1);
                        logger.info("PatientConnection has been updated with deactivate --{}", patientConnection);
                    }
                } else {
                    logger.info("There is currently no plan active for the user");
                }
            }
            if (action.equals(KproPatient.ACTIVATE)) {
                PatientConnection disconnectedPatient = patientConnectionRepo.findByPatientProfileAndConnectionStatus(
                        patientProfile, false);
                logger.info("PatientConnection --{}", disconnectedPatient);
                if (disconnectedPatient != null) {
                    //disconnectedPatient.setConnectionStatus(true);
                    Date date = new Date();
                    List<PatientConnection> patientconnection = patientConnectionRepo.findByPatientProfileAndStatus(
                            patientProfile, PlanStatus.FUTURE);
                    logger.info("Patients with Future plans --{}", patientconnection);
                    if (!patientconnection.isEmpty() && patientconnection.size() > 0) {
                        PatientConnection patientConnection1 = patientconnection.get(0);
                        // ConnectionPlan plan = patientConnection1.getPlan();
                        Date startDate = patientConnection1.getStartDateTimestamp();
                        logger.info("StartDate  -->{}", startDate);
                        logger.info("Date -->{}", date);
                        if (startDate.after(date)) {
                            patientConnection1.setStartDateTimestamp(date);
                            patientConnection1.setStatus(PlanStatus.ACTIVE);
                            disconnectedPatient.setConnectionStatus(true);
                        } else if (startDate.equals(date)) {
                            logger.info("Start date are equal");
                            patientConnection1.setStartDateTimestamp(startDate);
                            patientConnection1.setStatus(PlanStatus.ACTIVE);
                            disconnectedPatient.setConnectionStatus(true);
                        }
                    }
                    {
                        disconnectedPatient.setStatus(PlanStatus.ACTIVE);
                        disconnectedPatient.setStartDateTimestamp(date);
                        disconnectedPatient.setConnectionStatus(true);
                    }
                }
            }
        } else {
            logger.info("There is no patient with the given Uhid", uhid);
        }
    }

    @Transactional
    public void createPatient(CreatePatientRequest patientRequest) {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(patientRequest.getMrn());
        if (patientProfile == null) {
            PatientDto patientDto = postClient.createKardiaPatient(patientRequest.getMrn(), patientRequest.getEmail(),
                    patientRequest.getDob(), patientRequest.getFirstName(), patientRequest.getLastName(),
                    patientRequest.getSex().toString());

            if (patientDto != null) {
                String patientId = patientDto.getPatientId();

                if (patientId != null) {
                    logger.info(patientDto.getPatientId());

                    String response = postClient.createKardiaMobileUser(patientRequest.getEmail(),
                            patientRequest.getPassword(), patientRequest.getCountryCode(),
                            patientId);

                    // if (StringUtils.hasLength(response)) {
                    logger.info(response);
                    PatientProfile patient = new PatientProfile();
                    patient.setPatientId(patientId);
                    patient.setMrn(patientRequest.getMrn());
                    patient.setDob(patientRequest.getDob());
                    patient.setIsEmail(patientRequest.getEmail());
                    patient.setPhone(patientRequest.getPhone());
                    patient.setFirstName(patientRequest.getFirstName());
                    patient.setLastName(patientRequest.getLastName());
                    patient.setSex(patientRequest.getSex());
                    patient.setIsSms(patientRequest.getIsSms());
                    patient.setIsEmail(patientRequest.getIsEmail());
                    patientProfileRepo.save(patient);

                    ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(patientRequest.getConnectionTemplateId());

                    if (connectionPlan != null) {
                        PatientConnection patientConnection = new PatientConnection();
                        patientConnection.setPatientId(patientId);
                        patientConnection.setStartDate(patientRequest.getStartDate());
                        patientConnection.setEndDate(patientRequest.getEndDate());
                        patientConnection.setPlan(connectionPlan);
                        patientConnection.setEcgConsumed(patientRequest.getEcgConsumed());
                        patientConnection.setEcgLeft(patientRequest.getEcgLeft());
                        patientConnection.setConnectionStatus(Boolean.TRUE);
                        patientConnection.setStatus(PlanStatus.ACTIVE);
                        patientConnection.setEcgFromPlan(patientRequest.getEcgAllowed());
                        patientConnection.setPatientProfile(patient);
                        patientConnectionRepo.save(patientConnection);

                        //TODO : set start date end date timestamps
                    }
                    // }
                }
            }

        } else {
            logger.warn("This MRN ---> {} already exists", patientRequest.getMrn());
        }

    }
}
