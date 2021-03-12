package com.alivecor.api.controller;


import com.alivecor.data.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/report")
public class ReportApi {

    @Autowired
    private ReportService reportService;


    @GetMapping("/")
    public void generateEcgReport()
    {
        reportService.generateEcgReport();


    }



}
