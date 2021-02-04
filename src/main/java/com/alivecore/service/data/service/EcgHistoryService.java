package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.repo.EcgHistoryRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EcgHistoryService {
    Logger logger = LoggerFactory.getLogger(EcgHistoryService.class);

    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }


}
