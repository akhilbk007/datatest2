package com.alivecore.service.api.controller;

import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.service.ConnectionPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/connectionplan")
public class ConnectionPlanApi {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPlanApi.class);

    @Autowired
    private ConnectionPlanService connectionPlanService;

    @GetMapping(value = "/plan")
    @CrossOrigin
    public List<ConnectionPlan> getplandata(@RequestParam(value = "planCode", required = false) String planCode) {
        if (planCode != null && !planCode.isEmpty()) {
            return connectionPlanService.findByPlanCode(planCode);
        } else {
            logger.info("All plan code called....");
            return connectionPlanService.findAll();
        }
    }

    @GetMapping(value = "/test")
    @CrossOrigin
    public ResponseEntity getTest() {

        logger.info("All plan code called....");
        return ResponseEntity.accepted().build();
    }
}
