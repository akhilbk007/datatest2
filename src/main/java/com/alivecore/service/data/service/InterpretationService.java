package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.Interpretation;
import com.alivecore.service.data.db.repo.InterpretationRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterpretationService {
    Logger logger = LoggerFactory.getLogger(InterpretationService.class);

    @Autowired
    private InterpretationRepo interpretationRepo;

    public List<Interpretation> findAll() {
        return interpretationRepo.findAll();
    }

}
