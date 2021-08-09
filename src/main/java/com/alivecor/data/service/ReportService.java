package com.alivecor.data.service;

import com.alivecor.data.db.model.AlertsConfig;
import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.Practice;
import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.AlertsConfigRepo;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.PatientProfileRepo;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.dto.InterpretationDto;
import com.alivecor.data.dto.response.EcgLimitDto;
import com.alivecor.data.dto.response.EcgReportDto;
import com.alivecor.data.dto.response.ExpiryReportDto;
import com.alivecor.data.dto.response.PlanExpiryDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.PlanStatus;
import com.alivecor.utils.Utils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    Logger logger = LoggerFactory.getLogger(ReportService.class);

    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    @Autowired
    private PatientProfileRepo patientProfileRepo;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private AlertsConfigRepo alertsConfigRepo;

    @Autowired
    private UserRepository userRepository;

    /**
     * It is used to generate Ecg report of single or multiple patient
     * and sort them based upon the creation date of ecg
     *
     * @param fromDate
     * @param toDate
     * @param mrn
     * @return - List<EcgReportDto>
     * @throws ParseException
     */
    public List<EcgReportDto> generateEcgReport(Date fromDate, Date toDate, String mrn) throws ParseException {

        logger.info("Generate EcgReport triggered --{}", fromDate, toDate, mrn);
        List<EcgReportDto> ecgReportList = new ArrayList<>();
        logger.info("FromDate ---{}", fromDate);
        logger.info("ToDate  --{}", toDate);

        User user = Utils.getUser(userRepository);
        Practice practice = user.getPractice();

        List<Object[]> data;
        if (StringUtils.hasLength(mrn)) {
            data = ecgHistoryRepo.fetchEcgReportByMrn(fromDate, toDate, mrn, practice.getId());
        } else {
            data = ecgHistoryRepo.fetchEcgReport(fromDate, toDate, practice.getId());
        }

        logger.info("EcgReport -->{}", data.toString());
        for (Object[] obj : data) {
            EcgReportDto ecgReportDto = new EcgReportDto();
            String firstName = obj[0] != null ? (String) obj[0] : "";
            String lastName = obj[1] != null ? (String) obj[1] : "";
            String uhid = (String) obj[2];
            String dob = (String) obj[3];
            String phone = (String) obj[4];
            String plan = (String) obj[5];
            Date ecgTakenDate = (Date) obj[6];
            String deviceSerial = (String) obj[7];
            String remarks = (String) obj[8];
            Date responseDate = (Date) obj[9];
            int age;
            String patientFullName = firstName + " " + lastName;
            if (dob != null) {
                DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                Date dateOfBirth = format.parse(dob);
                age = Utils.getAge(dateOfBirth);
                ecgReportDto.setAge(age);
                logger.info("Age of the patient  ---{}", age);
            } else {
                logger.info("Patient dob is not present --{}", dob);
            }
            Type type = new TypeToken<InterpretationDto>() {
            }.getType();
            Gson gson = new Gson();
            InterpretationDto interpretation = gson.fromJson(remarks, type);
            String ecg_remarks = null;
            if (interpretation != null) {
                ecg_remarks = interpretation.getValue();
            }

            ecgReportDto.setPatientName(patientFullName);
            ecgReportDto.setMrn(uhid);
            ecgReportDto.setPhone(phone);
            ecgReportDto.setPlan(plan);
            ecgReportDto.setEcgTakenDate(ecgTakenDate);
            ecgReportDto.setEcgTakenTime(ecgTakenDate);
            ecgReportDto.setDeviceSerialNo(deviceSerial);
            ecgReportDto.setInterpretation(ecg_remarks);
            ecgReportDto.setRespondedDate(responseDate);
            ecgReportDto.setRespondedTime(responseDate);
            logger.info("EcgReport ---{}", ecgReportDto);
            ecgReportList.add(ecgReportDto);
        }
        Collections.sort(ecgReportList, new Comparator<EcgReportDto>() {
            public int compare(EcgReportDto m1, EcgReportDto m2) {
                return m2.getEcgTakenDate().compareTo(m1.getEcgTakenDate());
            }
        });
        return ecgReportList;
    }

    /**
     * Plan expiry report for  single
     * or multiple patients and sort them  based upon the end date of the given plan
     *
     * @param fromDate
     * @param toDate
     * @param mrn
     * @return - List<PlanExpiryDto>
     */
    public List<PlanExpiryDto> generatePlanExpiryReport(Date fromDate, Date toDate, String mrn) {
        logger.info("Generate planExpiryReport triggered --{}", fromDate, toDate, mrn);
        List<PlanExpiryDto> planExpiryList = new ArrayList<>();
        logger.info("FromDate ---{}", fromDate);
        logger.info("ToDate  --{}", toDate);

        User user = Utils.getUser(userRepository);
        Practice practice = user.getPractice();
        List<PatientConnection> patientConnection = patientConnectionRepo.findPlansByEndDate(fromDate, toDate, mrn, practice.getId());
        planExpiryList = patientConnection.stream().map(patConn -> {
            return new PlanExpiryDto(patConn);
        }).sorted(Comparator.comparing(PlanExpiryDto::getPlanEndDate)).collect(Collectors.toList());

        return planExpiryList;
    }


    /**
     * EcgLimitReport for single or multiple patient and sort them based
     * upon number of ecg left for a patient
     *
     * @param mrn
     * @return - List<EcgLimitDto>
     */
    public List<EcgLimitDto> generateEcgLimitReport(String mrn) {

        logger.info("Generate EcgLimitReport triggered --{}", mrn);
        List<EcgLimitDto> ecgLimitList;

        List<PatientConnection> patientConnection = patientConnectionRepo.findActivePlans(PlanStatus.Active, mrn);
        ecgLimitList = patientConnection.stream().map(patConn -> {
            return new EcgLimitDto(patConn);
        }).sorted(Comparator.comparing(EcgLimitDto::getEcgLeft)).
            collect(Collectors.toList());
        return ecgLimitList;
    }

    /* Plan expiry report for  single
     * or multiple patients and sort them  based upon plan expiry status (Already Expired, Near Expiry, Good to continue)
     *
     * @param fromDate
     * @param toDate
     * @param mrn
     * @return - List<ExpiryReportDto>
     */
    public List<ExpiryReportDto> generateExpiryReport(Date fromDate, Date toDate, String mrn) {
        List<ExpiryReportDto> expiryReportList;
        List<AlertsConfig> alertsConfigs = alertsConfigRepo.findAll();
        if (!CollectionUtils.isEmpty(alertsConfigs) && alertsConfigs.get(0) != null) {
            logger.info("FromDate ---> {}", fromDate);
            logger.info("ToDate ---> {}", toDate);

            User user = Utils.getUser(userRepository);
            Practice practice = user.getPractice();
            List<PatientConnection> patientConnection = patientConnectionRepo.findPlansByEndDate(fromDate, toDate, mrn, practice.getId());
            expiryReportList = patientConnection.stream().map(patConn -> {
                return new ExpiryReportDto(patConn, alertsConfigs.get(0).getNoEcgLeft(), alertsConfigs.get(0).getNoDayLeft());
            }).sorted(Comparator.comparing(ExpiryReportDto::getExpiryStatus)).collect(Collectors.toList());

            return expiryReportList;
        } else {
            throw new AlivecorException(AlivecorException.Reason.Conflict, "Empty Alerts Config", "Empty Alerts Config");
        }
    }
}