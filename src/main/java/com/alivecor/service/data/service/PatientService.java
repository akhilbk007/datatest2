package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.ConnectionPlan;
import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientProfile;
import com.alivecor.service.data.db.repo.ConnectionPlanRepo;
import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.PatientProfileRepo;
import com.alivecor.service.data.dto.MedantaPatientInfoDto;
import com.alivecor.service.data.dto.PatientDto;
import com.alivecor.service.data.dto.request.AddPlanRequest;
import com.alivecor.service.data.dto.request.CreatePatientRequest;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.remoteclient.GetClient;
import com.alivecor.service.remoteclient.MedantaGetClient;
import com.alivecor.service.remoteclient.PostClient;
import com.alivecor.service.util.definition.PlanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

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

        PatientProfile patientProfile = patientProfileRepo.findByMrn(mrn);
        if (patientProfile != null) {

            PatientConnection patientConnection = patientConnectionRepo
                .findCurrentPlan(patientProfile.getId());

            if (patientConnection == null) {

                PatientResource patientResource = new PatientResource();
                patientResource.setMrn(mrn);
                patientResource.setFirstName(patientProfile.getFirstName());
                patientResource.setLastName(patientProfile.getLastName());
                patientResource.setDob(patientProfile.getDob());
                patientResource.setIsEmail(patientProfile.getEmail());
                patientResource.setPhone(patientProfile.getPhone());
                patientResource.setIsEmail(patientProfile.getIsEmail());
                patientResource.setIsSms(patientProfile.getIsSms());
                patientResource.setSex(patientProfile.getSex());

                return patientResource;
            } else {
                return patientConnectionRepo.fetchPatient(mrn);
            }

        } else {
            logger.warn("Patient with MRN ---> {} dosesn't exist", mrn);
            return null;
        }
    }

    @Transactional
    public void createPatient(CreatePatientRequest patientRequest) {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(patientRequest.getMrn());
        if (patientProfile == null) {
            PatientDto patientDto = postClient.createKardiaPatient(patientRequest.getMrn(), patientRequest.getEmail(), patientRequest.getDob(),
                patientRequest.getFirstName(), patientRequest.getLastName(), patientRequest.getSex().toString());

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

    @Transactional
    public void addPlan(AddPlanRequest planRequest) {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(planRequest.getMrn());
        if (patientProfile != null) {

            if (planRequest.getEndDate() > planRequest.getStartDate()) {

                List<PatientConnection> patientConnections = patientConnectionRepo.findPatientConnections(patientProfile.getId());
                if (!CollectionUtils.isEmpty(patientConnections)) {

                    logger.info("Connections of Patient ---> {}", patientConnections);

                    if (planRequest.getStartDate() == patientConnections.get(0).getEndDate() + 86400000L) {
                        ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(planRequest.getConnectionTemplateId());

                        if (connectionPlan != null) {
                            PatientConnection patientConnection = new PatientConnection();
                            patientConnection.setPatientId(patientProfile.getPatientId());
                            patientConnection.setStartDate(planRequest.getStartDate());
                            patientConnection.setEndDate(planRequest.getEndDate());
                            patientConnection.setEcgConsumed(planRequest.getEcgConsumed());
                            patientConnection.setEcgLeft(planRequest.getEcgLeft());
                            patientConnection.setPlan(connectionPlan);
                            patientConnection.setConnectionStatus(Boolean.TRUE);
                            patientConnection.setPatientProfile(patientProfile);
                            patientConnection.setStatus(PlanStatus.FUTURE);
                            patientConnection.setEcgFromPlan(planRequest.getEcgAllowed());
                            // TODO : Set start date and end date timestamps

                            patientConnectionRepo.save(patientConnection);
                            logger.info("New plan successfuly added for patient ---> {}", planRequest.getMrn());

                        } else {
                            logger.warn("Plan with Id ---> {} doesn't exist", planRequest.getConnectionTemplateId());
                        }
                    } else {
                        logger.warn("Start date != last plan end date + 1");
                    }

                }
            } else {
                logger.warn("End Date > Start Date");
            }

        } else {
            logger.warn("Patient with MRN ---> {} dosesn't exist", planRequest.getMrn());
        }
    }
}
