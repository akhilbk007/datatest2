package com.alivecor.data.service;

import com.alivecor.data.db.model.*;
import com.alivecor.data.db.repo.*;
import com.alivecor.data.dto.MedantaPatientInfoDto;
import com.alivecor.data.dto.PatientDto;
import com.alivecor.data.dto.request.AddPlanRequest;
import com.alivecor.data.dto.request.CreatePatientRequest;
import com.alivecor.data.dto.request.UpdatePatientRequest;
import com.alivecor.data.dto.resource.OverlappingPlanResource;
import com.alivecor.data.dto.resource.PatientResource;
import com.alivecor.exception.AlivecorException;
import com.alivecor.remoteclient.GetClient;
import com.alivecor.remoteclient.MedantaGetClient;
import com.alivecor.remoteclient.PostClient;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PatientService {
    @Autowired
    private GetClient getClient;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private MedantaGetClient medantaGetClient;

    @Autowired
    private PostClient postClient;

    @Autowired
    private PatientTopupHistoryRepo patientTopupHistoryRepo;

    @Autowired
    PatientProfileRepo patientProfileRepo;

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TopupPlanRepo topupPlanRepo;

    Logger logger = LoggerFactory.getLogger(PatientService.class);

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

    /**
     * @param patientUhid
     * @return - Fetch patient from Medanta based upon the given uhid
     * @throws IOException
     */
    public MedantaPatientInfoDto searchPatient(String patientUhid) throws IOException {
        if (patientUhid.length() == 10) {
            logger.info("Fetching info of patient for uhid---{}", patientUhid);
            return medantaGetClient.getPatient(patientUhid);
        } else {
            throw new AlivecorException(AlivecorException.Reason.NotAcceptable, "Invalid Length of  UHID",
                    "Length of UHID should be 10 characters");
        }

    }

    /**
     * @param mrn
     * @return - Fetch existing patient from Daffodil DB
     * @throws ParseException
     */
    public PatientResource fetchPatient(String mrn) throws ParseException {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(mrn);
        if (patientProfile != null) {
            PatientConnection patientConnection = patientConnectionRepo
                    .findCurrentPlan(patientProfile.getId(), PlanStatus.Active);

            PatientResource patientResource = new PatientResource();

            if (patientConnection != null) {

                patientResource.setEcgConsumed(patientConnection.getEcgConsumed());
                patientResource.setEcgLeft(patientConnection.getEcgLeft());
                patientResource.setStartDateTimestamp(patientConnection.getStartDateTimestamp());
                patientResource.setEndDateTimestamp(patientConnection.getEndDateTimestamp());
                patientResource.setConnectionTemplateId(patientConnection.getPlan().getConnectionCode());
                patientResource.setConnectionStatus(patientConnection.getConnectionStatus());

                Integer ecgTopup = patientTopupHistoryRepo.getTopupForConnection(patientConnection);
                if (ecgTopup != null) {
                    patientResource.setEcgTopup(ecgTopup);
                    patientResource.setEcgAllowed(patientConnection.getEcgFromPlan() + ecgTopup);
                } else {
                    patientResource.setEcgAllowed(patientConnection.getEcgFromPlan());
                }
            }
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
            logger.warn("Patient with MRN ---> {} dosesn't exist", mrn);
            throw new AlivecorException(AlivecorException.Reason.NotFound, "Patient Not Found", "Patient with this MRN doesn't exist");
        }
    }

    /**
     * Deactivate patient and marks the current plan expire
     * @param uhid
     */
    @Transactional
    public void disconnectPatient(String uhid) {
        logger.info("disconnectPatient method called with param PatientUhid -->>>>{}", uhid);
        PatientProfile patientProfile = patientProfileRepo.findByMrn(uhid);
        if (patientProfile != null) {
            logger.info("PatientProfile --{}", patientProfile);

            PatientConnection patientConnection = patientConnectionRepo.findByPatientProfileAndStatus(patientProfile,
                    PlanStatus.Active);

            if (patientConnection != null) {

                List<PatientConnection> futureConnections = patientConnectionRepo.findByProfileAndStatus(patientProfile, PlanStatus.Future);
                if (!CollectionUtils.isEmpty(futureConnections)) {
                    /*Not disconnecting from Kpro in case of queued plans*/
                    /*Marking plan expire and connection status false in DF DB*/
                    patientConnection.setStatus(PlanStatus.Expire);
                    patientConnection.setConnectionStatus(false);
                    try {
                        patientConnectionRepo.save(patientConnection);
                    } catch (DataIntegrityViolationException e) {
                        throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                "database constraint violation", "database constraint violation in " +
                                "saving patientConnection");
                    }
                    logger.info("PatientConnection has been deactivated --{}", patientConnection);
                } else {
                    /*Calling kardia disconnect patient*/
                    String response = postClient.disconnectPatient(patientProfile.getPatientId());

                    if (response != null) {
                        /*Marking plan expire and connection status false in DF DB*/
                        patientConnection.setStatus(PlanStatus.Expire);
                        patientConnection.setConnectionStatus(false);
                        try {
                            patientConnectionRepo.save(patientConnection);
                        } catch (DataIntegrityViolationException e) {
                            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                    "database constraint violation", "database constraint violation in " +
                                    "saving patientConnection");
                        }
                        logger.info("PatientConnection has been deactivated --{}", patientConnection);
                    }
                }
            } else {
                logger.info("There is currently no plan active for the user");
                throw new AlivecorException(AlivecorException.Reason.BadRequest, "No Active plans",
                        "Currently there is no active plan available to be marked expired");
            }
        }
    }

    /**
     * Create patient in Kpro, mobile , Daffodil DB
     * @param patientRequest
     * @throws ParseException
     */
    @Transactional
    public void createPatient(CreatePatientRequest patientRequest) throws ParseException {

        validateCreatePatientRequest(patientRequest);
        PatientProfile patientProfile = patientProfileRepo.findByMrn(patientRequest.getMrn());
        if (patientProfile == null) {
            /* Calling Kpro's create patient      */
            PatientDto patientDto = postClient.createKardiaPatient(patientRequest.getMrn(), patientRequest.getEmail(),
                    patientRequest.getDob(), patientRequest.getFirstName(), patientRequest.getLastName(),
                    patientRequest.getSex().toString());

            if (patientDto != null) {
                String patientId = patientDto.getPatientId();
                logger.info("patientId id ----->: {}", patientDto.getPatientId());

                if (patientId != null) {
                    logger.info("Create Patient in Kpro ---> Success");
                    /*
                     * Calling Kpro's create Kardia Mobile User
                     */
                    String response = postClient.createKardiaMobileUser(patientRequest.getEmail(),
                            patientRequest.getPassword(), patientRequest.getCountryCode(),
                            patientId);

                    if (StringUtils.hasLength(response)) {
                        logger.info("Kpro's create mobile user --> {}", response);
                        /*
                         * Storing Data in patient_profile table
                         */
                        PatientProfile patient = new PatientProfile();
                        patient.setPatientId(patientId);
                        patient.setMrn(patientRequest.getMrn());
                        patient.setDob(patientRequest.getDob());
                        patient.setEmail(patientRequest.getEmail());
                        patient.setPhone(patientRequest.getPhone());
                        patient.setFirstName(patientRequest.getFirstName());
                        patient.setLastName(patientRequest.getLastName());
                        patient.setSex(patientRequest.getSex());
                        patient.setIsSms(patientRequest.getIsSms());
                        patient.setIsEmail(patientRequest.getIsEmail());

                        try {
                            patientProfileRepo.save(patient);
                        } catch (DataIntegrityViolationException e) {
                            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                    "database constraint violation", "database constraint violation in " +
                                    "saving PatientProfile");
                        }
                        /*
                         * Storing Data in patient_connection table
                         */
                        ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(patientRequest.getConnectionTemplateId());

                        if (connectionPlan != null) {
                            PatientConnection patientConnection = new PatientConnection();
                            patientConnection.setPatientId(patientId);
                            patientConnection.setStartDateTimestamp(Utils.convertUtcToIst(patientRequest.getStartDateTimestamp()));
                            if (connectionPlan.getDuration() != -1) {
                                patientConnection.setEndDateTimestamp(Utils.convertUtcToIst(patientRequest.getEndDateTimestamp()));
                            }
                            patientConnection.setPlan(connectionPlan);

                            if (patientRequest.getEcgConsumed() != null) {
                                patientConnection.setEcgConsumed(patientRequest.getEcgConsumed());
                            } else {
                                patientConnection.setEcgConsumed(0);
                            }

                            if (patientRequest.getEcgLeft() != null) {
                                patientConnection.setEcgLeft(patientRequest.getEcgLeft());
                            } else {
                                patientConnection.setEcgLeft(connectionPlan.getMaxEcg());
                            }

                            if (patientRequest.getEcgAllowed() != null) {
                                patientConnection.setEcgFromPlan(patientRequest.getEcgAllowed());
                            } else {
                                patientConnection.setEcgFromPlan(connectionPlan.getMaxEcg());
                            }

                            patientConnection.setConnectionStatus(Boolean.TRUE);
                            patientConnection.setStatus(PlanStatus.Active);
                            patientConnection.setPatientProfile(patient);
                            try {
                                patientConnectionRepo.save(patientConnection);
                            } catch (DataIntegrityViolationException e) {
                                throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                        "database constraint violation", "database constraint violation in " +
                                        "saving patientConnection");
                            }
                        } else {
                            throw new AlivecorException(AlivecorException.Reason.NotFound, "No Plan Found",
                                    "No plan Found with this connectionTemplateId");
                        }
                    } else {
                        logger.error("Error in Kpro's create mobile user");
                        throw new AlivecorException(AlivecorException.Reason.BadRequest, "Error while calling Kpro's Create Mobile User",
                                "Error while calling Kpro's Create Mobile User");
                    }
                } else {
                    logger.error("Error in KPro's create patient");
                    throw new AlivecorException(AlivecorException.Reason.BadRequest, "Error while calling Kpro's Create Patient",
                            "Error while calling Kpro's Create Patient");
                }
            } else {
                logger.error("Error in KPro's create patient");
                throw new AlivecorException(AlivecorException.Reason.BadRequest, "Error while calling Kpro's Create Patient",
                        "Error while calling Kpro's Create Patient");
            }
        } else {
            logger.warn("This MRN ---> {} already exists", patientRequest.getMrn());
            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                    "database constraint violation", "Patient wih this MRN " +
                    "already exists");
        }
    }

    /**
     * @param planRequest
     * @throws ParseException Update Daffodil DB with the added plan
     */
    @Transactional
    public void addPlan(AddPlanRequest planRequest) throws ParseException {

        validateAddPlanRequest(planRequest);
        PatientProfile patientProfile = patientProfileRepo.findByMrn(planRequest.getMrn());
        if (patientProfile != null) {

            if (planRequest.getEndDateTimestamp().after(planRequest.getStartDateTimestamp())) {
                List<PatientConnection> patientConnections = patientConnectionRepo.findPatientConnections(patientProfile.getId());
                if (!CollectionUtils.isEmpty(patientConnections)) {
                    logger.info("Connections of Patient ---> {}", patientConnections);

                    PatientConnection patConnCurrent = patientConnectionRepo.findCurrentPlan(patientProfile.getId(), PlanStatus.Active);

                    if (patConnCurrent == null) {

                        List<PatientConnection> futureOverlappingPlansList = patientConnectionRepo.findOverlappingFuturePlans(patientProfile
                                .getId(), planRequest.getStartDateTimestamp(), planRequest.getEndDateTimestamp(), PlanStatus.Future);

                        if (CollectionUtils.isEmpty(futureOverlappingPlansList)) {
                            ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(planRequest.getConnectionTemplateId());
                            if (connectionPlan != null) {
                                patConnCurrent = new PatientConnection();
                                patConnCurrent.setPatientId(patientProfile.getPatientId());
                                patConnCurrent.setStartDateTimestamp(Utils.convertUtcToIst(planRequest.getStartDateTimestamp()));
                                if (connectionPlan.getDuration() != -1) {
                                    patConnCurrent.setEndDateTimestamp(Utils.convertUtcToIst(planRequest.getEndDateTimestamp()));
                                }
                                patConnCurrent.setEcgConsumed(planRequest.getEcgConsumed());
                                patConnCurrent.setEcgLeft(planRequest.getEcgLeft());
                                patConnCurrent.setPlan(connectionPlan);
                                patConnCurrent.setConnectionStatus(Boolean.TRUE);
                                patConnCurrent.setPatientProfile(patientProfile);
                                patConnCurrent.setStatus(PlanStatus.Active);
                                patConnCurrent.setEcgFromPlan(planRequest.getEcgAllowed());
                                try {
                                    patientConnectionRepo.save(patConnCurrent);
                                } catch (DataIntegrityViolationException e) {
                                    throw new AlivecorException(AlivecorException.Reason.NotAcceptable, "database constraint" +
                                            " violation", "database constraint violation in saving patientConnection");

                                }
                                logger.info("New plan successfuly added for patient ---> {}", planRequest.getMrn());
                            } else {
                                logger.warn("Plan with Id ---> {} doesn't exist", planRequest.getConnectionTemplateId());
                                throw new AlivecorException(AlivecorException.Reason.NotFound, "No Plan Found",
                                        "No plan Found with this connectionTemplateId");
                            }
                        } else {
                            List<OverlappingPlanResource> overlappingPlans = new ArrayList<>();

                            for (PatientConnection patConn : futureOverlappingPlansList) {
                                OverlappingPlanResource planResource = new OverlappingPlanResource();
                                planResource.setStartDateTimestamp(patConn.getStartDateTimestamp());
                                planResource.setEndDateTimestamp(patConn.getEndDateTimestamp());
                                overlappingPlans.add(planResource);
                            }
                            logger.info("Future plan already exit with the given startDate and endDate ---->{}",
                                    futureOverlappingPlansList);
                            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Plans will overlap in " +
                                    "this date range", overlappingPlans.toString());
                        }
                    } else {
                        Optional<PatientConnection> patientConnection = patientConnectionRepo.findLatestPatientConnection(planRequest.getMrn());
                        if (patientConnection.isPresent()) {
                            Date latestPlanEndDate = Utils.convertUtcToIst(patientConnection.get().getEndDateTimestamp());
                            logger.info("Lastest Plan end Date ---> {}", Utils.getDayStartTime(patientConnection.get().getEndDateTimestamp(), 0));
                            logger.info("Valid start Date ----> {}", Utils.getDayStartTime(patientConnection.get().getEndDateTimestamp(), 1));
                            if (Utils.getDayStartTime(planRequest.getStartDateTimestamp(), 0)
                                    .equals(Utils.getDayStartTime(patientConnection.get().getEndDateTimestamp(), 1))) {

                                ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(planRequest.getConnectionTemplateId());
                                if (connectionPlan != null) {
                                    PatientConnection patConn = new PatientConnection();
                                    patConn.setPatientId(patientProfile.getPatientId());
                                    patConn.setStartDateTimestamp(Utils.convertUtcToIst(planRequest.getStartDateTimestamp()));
                                    if (connectionPlan.getDuration() != -1) {
                                        patConn.setEndDateTimestamp(Utils.convertUtcToIst(planRequest.getEndDateTimestamp()));
                                    }
                                    patConn.setEcgConsumed(planRequest.getEcgConsumed());
                                    patConn.setEcgLeft(planRequest.getEcgLeft());
                                    patConn.setPlan(connectionPlan);
                                    patConn.setConnectionStatus(Boolean.TRUE);
                                    patConn.setPatientProfile(patientProfile);
                                    patConn.setStatus(PlanStatus.Future);
                                    patConn.setEcgFromPlan(planRequest.getEcgAllowed());
                                    try {
                                        patientConnectionRepo.save(patConn);
                                    } catch (DataIntegrityViolationException e) {
                                        throw new AlivecorException(AlivecorException.Reason.NotAcceptable, "database constraint" +
                                                " violation", "database constraint violation in saving patientConnection");

                                    }
                                    logger.info("New plan successfuly added for patient ---> {}", planRequest.getMrn());
                                } else {
                                    logger.warn("Plan with Id ---> {} doesn't exist", planRequest.getConnectionTemplateId());
                                    throw new AlivecorException(AlivecorException.Reason.NotFound, "No Plan Found",
                                            "No plan Found with this connectionTemplateId");
                                }
                            } else {
                                logger.warn("Start date != last plan end date + 1");
                                throw new AlivecorException(AlivecorException.Reason.BadRequest, "Invalid start Date", "Latest Plan of this patient is " +
                                        "supposed to be ended on " + latestPlanEndDate);
                            }
                        }
                    }
                }
            } else {
                logger.warn("End Date > Start Date");
                throw new AlivecorException(AlivecorException.Reason.BadRequest,
                        "Start Date > End Date", "Start Date can't be greater than end date");
            }
        } else {
            logger.warn("Patient with MRN ---> {} dosesn't exist", planRequest.getMrn());
            throw new AlivecorException(AlivecorException.Reason.NotFound, "Patient Not Found", "Patient with this MRN doesn't exist");
        }
    }

    /**
     * @param mrn
     * @param patient
     * @throws ParseException Updates the patient details , plans & topup
     */
    public void updatePatient(String mrn, UpdatePatientRequest patient) throws ParseException {

        validateUpdatePlan(patient);
        logger.info("updatePatient method called mrn : {}, patient data : {}", mrn, patient.toString());
        User user = getUser();
        PatientProfile patientProfile = patientProfileRepo.findByMrn(mrn);
        logger.info("user : {}, Patient profile -->{}", user, patientProfile);

        if (patientProfile != null) {
            String dob = patientProfile.getDob();
            //postClient.createKardiaPatient(patient.getMrn(), patient.getPhone(), patient.getEmail(), dob);
            patientProfile.setPhone(patient.getPhone());
            patientProfile.setEmail(patient.getEmail());
            patientProfile.setIsSms(patient.isSms());
            patientProfile.setIsEmail(patient.isEmail());

            try {
                patientProfileRepo.save(patientProfile);
            } catch (DataIntegrityViolationException e) {
                throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                        "database constraint violation", "database constraint violation in " +
                        "saving patientProfile");
            }
            logger.info("Patient Profile object saved---->{}", patientProfile);


            PatientConnection patientConnection = patientConnectionRepo.findByPatientProfileAndStatus(patientProfile,
                    PlanStatus.Active);
            logger.info("Patient Connection present --{}", patientConnection);
            if (patientConnection != null) {
                ConnectionPlan plan = patientConnection.getPlan();
                String connectionCode = plan.getConnectionCode();
                Integer ecgTop = patient.getEcgTopup();
                logger.info("top up data : {}", ecgTop);

                /* update the topup if connection code of the active
                plan and the connection code in request are same */

                if (connectionCode.equals(patient.getConnectionId()) && ecgTop != null && ecgTop > 0 && ecgTop <= 100) {

                    Date currentDate = new Date();
                    PatientTopupHistory patientTopupHistory = new PatientTopupHistory();
                    patientTopupHistory.setPatientConnection(patientConnection);
                    patientTopupHistory.setEcgTopup(patient.getEcgTopup());
                    patientTopupHistory.setTopupTimestamp(Utils.convertUtcToIst(currentDate));
                    Date planEndDateTimestamp = Utils.convertUtcToIst(patientConnection.getEndDateTimestamp());
                    patientTopupHistory.setUser(user);
                    logger.info(" current date : {}, Plan end date : {}", currentDate, planEndDateTimestamp);

                    Date dt = updateDate(currentDate, 30);
                    logger.info("CurrentDate ---{}", currentDate);
                    logger.info("top up expiry date with addition of 30 days : {}", dt);

                    if (planEndDateTimestamp != null) {
                        if (planEndDateTimestamp.before(dt)) {
                            logger.info("plan expiry date is less then top up date");
                            patientTopupHistory.setExpireTimestamp(Utils.convertUtcToIst(planEndDateTimestamp));
                        } else {
                            logger.info("plan expiry date is greater then top up date");
                            patientTopupHistory.setExpireTimestamp(Utils.convertUtcToIst(dt));
                        }
                    } else {
                        logger.info("Adding topup to an Outright sale plan");
                        patientTopupHistory.setExpireTimestamp(dt);
                    }
                    logger.info("Final top up expiry date---------> : {}", patientTopupHistory.getExpireTimestamp());

                    try {
                        patientTopupHistoryRepo.save(patientTopupHistory);
                    } catch (DataIntegrityViolationException e) {
                        throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                "database constraint violation", "database constraint violation in " +
                                "saving patientTopup");
                    }
                    logger.info("PatientTopup Object saved -->{}", patientTopupHistory);
                    int ecgLeft = patientConnection.getEcgLeft() + patientTopupHistory.getEcgTopup();
                    patientConnection.setEcgLeft(ecgLeft);
                    try {
                        patientConnectionRepo.save(patientConnection);
                    } catch (DataIntegrityViolationException e) {
                        throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                "database constraint violation", "database constraint violation in " +
                                "saving patientConnectionRepo");
                    }
                }
                /*if connection code are different then it expire the
                current plan  and adds the new plan for patient*/
                else if (!connectionCode.equals(patient.getConnectionId())) {
                    ConnectionPlan connPlan = connectionPlanRepo.findByConnectionCode(patient.getConnectionId());
                    if (connPlan != null) {
                        patientConnection.setStatus(PlanStatus.Expire);
                        try {
                            patientConnectionRepo.save(patientConnection);
                            logger.info("Plan of the patient has been marked expired", patientConnection);

                        } catch (DataIntegrityViolationException e) {
                            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                    "database constraint violation", "database constraint violation in " +
                                    "saving patientConnection");
                        }
                        List<PatientConnection> futurePlanList = patientConnectionRepo.findOverlappingFuturePlans(patientProfile
                                .getId(), patient.getStartDate(), patient.getEndDate(), PlanStatus.Future);


                        if (CollectionUtils.isEmpty(futurePlanList)) {
                            ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(patient.getConnectionId());
                            logger.info("Patient profile for saving patient in patient connection---{}", patientProfile);
                            PatientConnection patientPlan = new PatientConnection();
                            patientPlan.setPlan(connectionPlan);
                            patientPlan.setStartDateTimestamp(Utils.convertUtcToIst(patient.getStartDate()));
                            patientPlan.setEndDateTimestamp(Utils.convertUtcToIst(patient.getEndDate()));
                            patientPlan.setStatus(PlanStatus.Active);
                            patientPlan.setConnectionStatus(true);
                            patientPlan.setPatientProfile(patientProfile);
                            patientPlan.setPatientId(patientProfile.getPatientId());
                            patientPlan.setEcgLeft(connectionPlan.getMaxEcg());
                            patientPlan.setEcgFromPlan(connectionPlan.getMaxEcg());
                            try {
                                patientConnectionRepo.save(patientPlan);
                                logger.info("New plan has been added for the patient");

                            } catch (DataIntegrityViolationException e) {
                                throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                                        "database constraint violation", "database constraint violation in " +
                                        "saving patientConnectionRepo");
                            }
                        } else {

                            List<OverlappingPlanResource> overlappingPlans = new ArrayList<>();

                            for (PatientConnection patConn : futurePlanList) {
                                OverlappingPlanResource planResource = new OverlappingPlanResource();
                                planResource.setStartDateTimestamp(patConn.getStartDateTimestamp());
                                planResource.setEndDateTimestamp(patConn.getEndDateTimestamp());
                                overlappingPlans.add(planResource);
                            }
                            logger.info("Future plan already exit with the given startDate and endDate ---->{}",
                                    futurePlanList);
                            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Plans will overlap in " +
                                    "this date range", overlappingPlans.toString());

                        }
                    }
                }
            }
            /*if currently there is no active plan for the user
             then make the current updated plan as active */
            else {
                logger.info("No Active Plan found for the patient ----> {}", mrn);
                ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode(patient.getConnectionId());
                logger.info("Patient profile for saving patient in patient connection---{}", patientProfile);
                PatientConnection patientPlan = new PatientConnection();
                patientPlan.setPlan(connectionPlan);
                patientPlan.setStartDateTimestamp(Utils.convertUtcToIst(patient.getStartDate()));
                patientPlan.setEndDateTimestamp(Utils.convertUtcToIst(patient.getEndDate()));
                patientPlan.setStatus(PlanStatus.Active);
                patientPlan.setConnectionStatus(true);
                patientPlan.setPatientProfile(patientProfile);
                patientPlan.setPatientId(patientProfile.getPatientId());
                patientPlan.setEcgLeft(connectionPlan.getMaxEcg());
                patientPlan.setEcgFromPlan(connectionPlan.getMaxEcg());
                try {
                    patientConnectionRepo.save(patientPlan);
                    logger.info("Active plan has been added for the patient ---> {}", mrn);

                } catch (DataIntegrityViolationException e) {
                    throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                            "database constraint violation", "database constraint violation in " +
                            "saving patientConnectionRepo");
                }
            }
        } else {
            throw new AlivecorException(AlivecorException.Reason.NotFound,
                    "Invalid mrn", "patient does not exist with the given mrn");
        }
    }

    private Date updateDate(Date dt, int days) {
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(dt);
        c.add(Calendar.DATE, days);
        date = c.getTime();
        return date;
    }

    /**
     * @return - returns details of the currently logged in user
     */
    private User getUser() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        logger.info("Details inside user object-->{} ", email);
        Optional<User> loggedInUser = userRepository.findByEmail(email);
        User user = new User();
        if (loggedInUser.isPresent()) {
            user = loggedInUser.get();
            logger.info("User details --{}", user);
        }
        return user;
    }

    @Transactional
    public void updatePatient() {
        try {
            List<PatientConnection> patConns = patientConnectionRepo.findAll();
            if (!CollectionUtils.isEmpty(patConns)) {
                patConns.forEach(patientConnection -> {
                            logger.info("patient Id : {}", patientConnection.getPatientId());
                            String patientId = patientConnection.getPatientId();

                            Optional<PatientProfile> patient = patientProfileRepo.findByPatientId(patientId);
                            if (patient.isPresent()) {
                                logger.info("Patient present with data -> {}", patient.get().toString());
                            } else {

                                PatientDto patientDto = getPatient(patientId);
                                logger.info("patientDto --->{}", patientDto.toString());

                                if (patientDto != null && StringUtils.hasLength(patientDto.getMrn())) {
                                    PatientProfile patientProfile = new PatientProfile();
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
                                    logger.info("patient saved with detail --->{}", patientDto.toString());
                                    patientConnection.setPatientProfile(patientProfile);
                                    patientConnection.setEcgFromPlan(patientConnection.getPlan().getMaxEcg());
                                    patientConnectionRepo.save(patientConnection);
                                    logger.info("patient connection updated for patient : {}", patientConnection.getPatientId());
                                }
                            }
                        }
                );
            }
        } catch (DataIntegrityViolationException e) {
            throw new AlivecorException(AlivecorException.Reason.NotAcceptable,
                    "database constraint violation", "database constraint violation in " +
                    "saving PatientProfile");
        } catch (Exception ex) {
            logger.error("Something went wrong with update patient" + ex.getStackTrace());
        }
    }

    private void validateCreatePatientRequest(CreatePatientRequest patientRequest) {

        if (!StringUtils.hasLength(patientRequest.getMrn())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "MRN can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getEmail())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Email can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getPhone())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Phone no can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getFirstName())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "First Name can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getPassword())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Password can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getCountryCode())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Country code can't be null or empty");
        }
        if (!StringUtils.hasLength(patientRequest.getConnectionTemplateId())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Connection Template Id can't be null or empty");
        }
//        if (!isValid(patientRequest.getEmail(), "^([a-zA-Z0-9_\\-\\.]+)@([a-zA-Z0-9_\\-\\.]+)\\.([a-zA-Z]{2,5})$")) {
//            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Invalid Email Format", "Invalid Email Format");
//        }
        if (patientRequest.getEndDateTimestamp() == null || patientRequest.getStartDateTimestamp() == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                    "Date parameters are mandatory for creating patient");
        }
    }

    private static boolean isValid(String value, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(value);
        return matcher.matches();
    }

    private void validateAddPlanRequest(AddPlanRequest planRequest) {

        if (!StringUtils.hasLength(planRequest.getMrn())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "MRN can't be null or empty");
        }
        if (!StringUtils.hasLength(planRequest.getConnectionTemplateId())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Connection Template Id can't be null or empty");
        }
        if (planRequest.getStartDateTimestamp() == null || planRequest.getEndDateTimestamp() == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                    "Date parameters are mandatory for adding plan");
        }
    }

    private void validateUpdatePlan(UpdatePatientRequest updatePatientRequest) {
        if (!StringUtils.hasLength(updatePatientRequest.getConnectionId())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "ConnectionCode can't be null or empty");
        }
        if (!StringUtils.hasLength(updatePatientRequest.getEmail())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Email can't be null or empty");
        }
        if (!StringUtils.hasLength(updatePatientRequest.getPhone())) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Empty/null Field", "Phone no can't be null or empty");
        }
//        if (!isValid(updatePatientRequest.getEmail(), "^([a-zA-Z0-9_\\-\\.]+)@([a-zA-Z0-9_\\-\\.]+)\\.([a-zA-Z]{2,5})$")) {
//            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Invalid Email Format", "Invalid Email Format");
//        }
    }


}
