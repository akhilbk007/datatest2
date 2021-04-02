package com.alivecor.api.controller;


import com.alivecor.data.dto.request.ReportRequest;
import com.alivecor.data.dto.response.EcgLimitDto;
import com.alivecor.data.dto.response.EcgReportDto;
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

    @PostMapping("ecg")
    public List<EcgReportDto> generateEcgReport(@RequestBody ReportRequest reportRequest) throws ParseException {
        logger.info("FromDate ---{}", reportRequest.getFromDate());
        logger.info("ToDate  --{}", reportRequest.getToDate());
        if (reportRequest.getFromDate() == null || reportRequest.getToDate() == null) {
            throw new AlivecorException(AlivecorException.Reason.BadRequest, "Required parameter missing",
                "FromDate, ToDate or both missing. ");
        }
        List<EcgReportDto> ecgReportDtoList = reportService.generateEcgReport(reportRequest);
        return ecgReportDtoList;
    }

    @PostMapping("plan")
    public List<PlanExpiryDto> generatePlanExpiryReport(@RequestBody ReportRequest reportRequest) {
        logger.info("FromDate ---{}", reportRequest.getFromDate());
        logger.info("ToDate  --{}", reportRequest.getToDate());

        List<PlanExpiryDto> planExpiryDto = reportService.generatePlanExpiryReport(reportRequest);
        return planExpiryDto;
    }

    @PostMapping("ecgLimit")
    public List<EcgLimitDto> generateEcgLimitreport(@RequestBody ReportRequest reportRequest) {
        Date fromDate = reportRequest.getFromDate();
        Date toDate = reportRequest.getToDate();
        String mrn = reportRequest.getMrn();
        logger.info("FromDate ---{}", reportRequest.getFromDate());
        logger.info("ToDate  --{}", reportRequest.getToDate());
        List<EcgLimitDto> ecgLimitList = reportService.generateEcgLimitReport(mrn);
        return ecgLimitList;
    }
}
