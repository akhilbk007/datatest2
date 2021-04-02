package com.alivecor.data.service;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import com.alivecor.data.db.repo.PatientConnectionRepo;
import com.alivecor.data.db.repo.PatientProfileRepo;
import com.alivecor.data.dto.InterpretationDto;
import com.alivecor.data.dto.request.ReportRequest;
import com.alivecor.data.dto.response.EcgLimitDto;
import com.alivecor.data.dto.response.EcgReportDto;
import com.alivecor.data.dto.response.PlanExpiryDto;
import com.alivecor.utils.PlanStatus;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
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

    /* It is used to generate Ecg report of a patient
     and sort them based upon the creation date of ecg*/

    public List<EcgReportDto> generateEcgReport(ReportRequest reportRequest) throws ParseException {

        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();

        List<EcgReportDto> ecgReportList = new ArrayList<>();
        logger.info("FromDate ---{}", fromDate);
        logger.info("ToDate  --{}", toDate);

        List<Object[]> data;
        if (StringUtils.hasLength(mrn)) {
            data = ecgHistoryRepo.fetchEcgReportByMrn(fromDate, toDate, mrn);
        } else {
            data = ecgHistoryRepo.fetchEcgReport(fromDate, toDate);
        }

        logger.info("EcgReport -->{}", data.toString());
        for (Object[] obj : data) {
            EcgReportDto ecgReportDto = new EcgReportDto();
            String firstName = (String) obj[0];
            String lastName = (String) obj[1];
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
                age = getAge(dateOfBirth);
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
            ecgReportDto.setDeviceSerialNo(deviceSerial);
            ecgReportDto.setInterpretation(ecg_remarks);
            ecgReportDto.setRespondedDate(responseDate);
            logger.info("EcgReport ---{}", ecgReportDto);
            ecgReportList.add(ecgReportDto);
        }
        Collections.sort(ecgReportList, new Comparator<EcgReportDto>() {
            public int compare(EcgReportDto m1, EcgReportDto m2) {
                return m1.getEcgTakenDate().compareTo(m2.getEcgTakenDate());
            }
        });
        return ecgReportList;
    }

    /* It is used to generate plan expiry report for patient and sort
    them based upon the endDate of plan */
    public List<PlanExpiryDto> generatePlanExpiryReport(ReportRequest reportRequest) {

        List<PlanExpiryDto> planExpiryDto = new ArrayList<>();
        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();
        logger.info("FromDate ---{}", fromDate);
        logger.info("ToDate  --{}", toDate);
        List<PatientConnection> patientConnection = patientConnectionRepo.findPlansByEndDate(fromDate, toDate, mrn);
        for (PatientConnection patConn : patientConnection) {
            PlanExpiryDto planExpiry = new PlanExpiryDto();
            String firstName = patConn.getPatientProfile().getFirstName();
            String lastName = patConn.getPatientProfile().getLastName();
            String patientFullName = firstName + " " + lastName;
            planExpiry.setName(patientFullName);
            planExpiry.setMrn(patConn.getPatientProfile().getMrn());
            planExpiry.setPhone(patConn.getPatientProfile().getPhone());
            planExpiry.setEmail(patConn.getPatientProfile().getEmail());
            planExpiry.setPlanStartDate(patConn.getStartDateTimestamp());
            planExpiry.setPlanEndDate(patConn.getEndDateTimestamp());
            planExpiryDto.add(planExpiry);

            logger.info("PlanExpiry ---{}", planExpiryDto);

        }
        Collections.sort(planExpiryDto, new Comparator<PlanExpiryDto>() {
            public int compare(PlanExpiryDto m1, PlanExpiryDto m2) {
                return m1.getPlanEndDate().compareTo(m2.getPlanEndDate());
            }
        });
        logger.info("After sorting list ---{}", planExpiryDto);
        return planExpiryDto;
    }

    /*It is used to generate report based upon the ecg left
    for the patient and sort them according to the ecg left*/
    public List<EcgLimitDto> generateEcgLimitReport(String mrn) {

        List<EcgLimitDto> ecgLimitList = new ArrayList<>();
        // List<PatientConnection> patientConnection = patientConnectionRepo.findActivePlans(fromDate, toDate, PlanStatus.Active, mrn);

        List<PatientConnection> patientConnection = patientConnectionRepo.findActivePlans(PlanStatus.Active, mrn);

        ecgLimitList = patientConnection.stream().map(patConn -> {
            return new EcgLimitDto(patConn);
        }).sorted(Comparator.comparing(EcgLimitDto::getEcgLeft)).
            //        }).sorted(Comparator.comparing(EcgLimitDto::getEcgLeft).reversed()).
                collect(Collectors.toList());
//            .sort(Comparator.comparing(EcgLimitDto::getEcgLeft));


////        for (PatientConnection patConn : patientConnection) {\
//        patientConnection.forEach(patConn -> {
//            EcgLimitDto ecgLimit = new EcgLimitDto();
//            String firstName = patConn.getPatientProfile().getFirstName();
//            String lastName = patConn.getPatientProfile().getLastName();
//            String patientFullName = firstName + " " + lastName;
//            ecgLimit.setName(patientFullName);
//            ecgLimit.setMrn(patConn.getPatientProfile().getMrn());
//            ecgLimit.setPhone(patConn.getPatientProfile().getPhone());
//            ecgLimit.setEmail(patConn.getPatientProfile().getEmail());
//            ecgLimit.setExpiryDate(patConn.getEndDateTimestamp());
//            ecgLimit.setEcgLeft(patConn.getEcgLeft());
//            ecgLimit.setPlanName(patConn.getPlan().getName());
//            ecgLimit.setDuration(patConn.getPlan().getDuration());
//            ecgLimit.setMaxEcg(patConn.getPlan().getMaxEcg());
//            ecgLimitList.add(ecgLimit);
//        });
////        }
//        Collections.sort(ecgLimitList, new Comparator<EcgLimitDto>() {
//            public int compare(EcgLimitDto o1, EcgLimitDto o2) {
//                return o1.getEcgLeft() - o2.getEcgLeft();
//            }
//        });
        return ecgLimitList;
    }

    public int getAge(Date dateOfBirth) {
        int age = 0;
        Calendar born = Calendar.getInstance();
        Calendar now = Calendar.getInstance();
        if (dateOfBirth != null) {
            now.setTime(new Date());
            born.setTime(dateOfBirth);
            if (born.after(now)) {
                throw new IllegalArgumentException("Can't be born in the future");
            }
            age = now.get(Calendar.YEAR) - born.get(Calendar.YEAR);
            if (now.get(Calendar.DAY_OF_YEAR) < born.get(Calendar.DAY_OF_YEAR)) {
                age -= 1;
            }
        }
        return age;
    }
}