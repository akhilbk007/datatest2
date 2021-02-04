package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientConnectionService {
    Logger logger = LoggerFactory.getLogger(PatientConnectionService.class);

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    public List<PatientConnection> findAll() {
        return patientConnectionRepo.findAll();
    }

}
