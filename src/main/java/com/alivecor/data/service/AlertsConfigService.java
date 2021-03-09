package com.alivecor.data.service;

import com.alivecor.data.db.model.AlertsConfig;
import com.alivecor.data.db.repo.AlertsConfigRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertsConfigService {
    Logger logger = LoggerFactory.getLogger(ConnectionPlanService.class);

    @Autowired
    private AlertsConfigRepo alertsConfigRepo;

    public List<AlertsConfig> findAll() {
        return alertsConfigRepo.findAll();
    }
}
