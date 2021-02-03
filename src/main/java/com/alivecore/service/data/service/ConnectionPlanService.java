package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.repo.ConnectionPlanRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConnectionPlanService {
    Logger logger = LoggerFactory.getLogger(ConnectionPlanService.class);

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    public List<ConnectionPlan> findAll() {
        return connectionPlanRepo.findAll();
    }

    public List<ConnectionPlan> findByPlanCode(String code) {
        return connectionPlanRepo.findByconnectionCode(code);
    }

}
