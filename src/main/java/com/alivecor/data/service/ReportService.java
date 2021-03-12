package com.alivecor.data.service;

import com.alivecor.data.db.model.EcgHistory;
import com.alivecor.data.db.repo.EcgHistoryRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    Logger logger = LoggerFactory.getLogger(ReportService.class);


    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    public void generateEcgReport() {

       List<EcgHistory> ecgHistory = ecgHistoryRepo.fetchEcgReport();
       logger.info("EcgReport -->{}", ecgHistory);







    }
}
