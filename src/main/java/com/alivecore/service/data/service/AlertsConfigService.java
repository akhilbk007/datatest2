package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.AlertsConfig;
import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.repo.AlertsConfigRepo;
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
