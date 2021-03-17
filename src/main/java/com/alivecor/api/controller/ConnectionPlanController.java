package com.alivecor.api.controller;



import com.alivecor.data.db.model.ConnectionPlan;
import com.alivecor.data.dto.response.ConnectionDto;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import com.alivecor.data.service.ConnectionPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.util.List;

@RestController
@RequestMapping("/api/connectionplan")
public class ConnectionPlanController {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPlanController.class);

    @Autowired
    private ConnectionPlanService connectionPlanService;

    @Autowired
    private ModelMapper modelMapper;

    public ConnectionPlanController(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.modelMapper.typeMap(ConnectionPlan.class, ConnectionDto.class).addMapping(ConnectionPlan::getConnectionCode, ConnectionDto::setConnectionTemplateId);
    }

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

    @GetMapping(value = "/all-plan")
    public List<ConnectionDto> getAllPlan() {
        List<ConnectionPlan> connectionPlan = connectionPlanService.findAll();
        logger.info("Connection plan --->" + connectionPlan);
        Type listType = new TypeToken<List<ConnectionDto>>() {}.getType();
        List<ConnectionDto> connectionDto = modelMapper.map(connectionPlan, listType);
        return connectionDto;
    }

}
