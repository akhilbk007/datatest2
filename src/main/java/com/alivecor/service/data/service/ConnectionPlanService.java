package com.alivecor.service.data.service;

import com.alivecor.service.data.db.model.ConnectionPlan;
import com.alivecor.service.data.db.repo.ConnectionPlanRepo;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class ConnectionPlanService {
    Logger logger = LoggerFactory.getLogger(ConnectionPlanService.class);

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<ConnectionPlan> findAll() {
        return connectionPlanRepo.findAll();
    }

    public List<ConnectionPlan> findByPlanCode(String code) {
        return connectionPlanRepo.findByconnectionCode(code);
    }

  /*  @GetMapping(value = "/all-plan")
    public List<ConnectionDto> getAllPlan() {
        List<ConnectionPlan> connectionPlan = connectionPlanService.findAll();
        logger.info("Connection plan --->" + connectionPlan);
        Type listType = new TypeToken<List<ConnectionDto>>() {}.getType();
        List<ConnectionDto> connectionDto = modelMapper.map(connectionPlan, listType);
        return connectionDto;
    }*/

}
