/*This class is used to generate all the required reports for the patients*/

package com.alivecor.api.controller;

import com.alivecor.data.dto.request.ReportRequest;
import com.alivecor.data.dto.response.EcgLimitDto;
import com.alivecor.data.dto.response.EcgReportDto;
import com.alivecor.data.dto.response.ExpiryReportDto;
import com.alivecor.data.dto.response.PlanExpiryDto;
import com.alivecor.data.service.ReportService;
import com.alivecor.exception.AlivecorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/report/")
public class ReportApi {
    @Autowired
    private ReportService reportService;

    Logger logger = LoggerFactory.getLogger(ReportApi.class);


    /**
     * This api is used to generate ecg report for a single patient  or multiple patients
     *
     * @param reportRequest
     * @return - List<EcgReport>
     * @throws ParseException
     */
    @PostMapping("ecg")
    public List<EcgReportDto> ecgReport(@RequestBody ReportRequest reportRequest) throws ParseException {
        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();
        logger.info("EcgReport ---{}", fromDate, toDate, mrn);
        if (fromDate == null || toDate == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                "Date parameters are mandatory for ecg report");
        }
        List<EcgReportDto> ecgReportDtoList = reportService.generateEcgReport(fromDate, toDate, mrn);
        return ecgReportDtoList;
    }


    /**
     * This api is used to generate plan expiry report for  single patient
     * or a multiple patient based upon the end date of the given plan
     *
     * @param reportRequest
     * @return - List<PlanExpiryDto>
     */
    @PostMapping("plan")
    public List<PlanExpiryDto> planExpiryReport(@RequestBody ReportRequest reportRequest) {

        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();
        logger.info("PlanExpiryReport ---{}", fromDate, toDate, mrn);
        if (fromDate == null || toDate == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                "Date parameters is mandatory for plan expiry report ");
        }

        List<PlanExpiryDto> planExpiryDto = reportService.generatePlanExpiryReport(fromDate, toDate, mrn);
        return planExpiryDto;
    }

    /**
     * This api is used to generate ecgLimitReport for  single patient or multiple
     * patient and displays number of ecg left in the current plan
     *
     * @param reportRequest
     * @return - List<EcgLimitDto>
     */
    @PostMapping("ecgLimit")
    public List<EcgLimitDto> ecgLimitReport(@RequestBody ReportRequest reportRequest) {
        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();
        logger.info("EcgLimitReport ---{}", fromDate, toDate, mrn);
        List<EcgLimitDto> ecgLimitList = reportService.generateEcgLimitReport(mrn);
        return ecgLimitList;
    }

    /**
     * This api is used to generate plan expiry report for  single patient
     * or a multiple patient based upon the end date of the given plan
     * or no. of ecg left
     *
     * @param reportRequest
     * @return - List<ExpiryReportDto>
     */
    @PostMapping("expiry")
    public List<ExpiryReportDto> expiryReport(@RequestBody ReportRequest reportRequest) {

        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();

        if (fromDate == null || toDate == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                "Date parameters is mandatory for plan expiry report ");
        }

        List<ExpiryReportDto> expiryReportDtoList = reportService.generateExpiryReport(fromDate, toDate, mrn);
        return expiryReportDtoList;
    }
}
