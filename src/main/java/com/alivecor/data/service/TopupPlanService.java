package com.alivecor.data.service;

import com.alivecor.data.db.model.TopupPlan;
import com.alivecor.data.db.repo.TopupPlanRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopupPlanService {

    @Autowired
    private TopupPlanRepo topupPlanRepo;

    Logger logger = LoggerFactory.getLogger(TopupPlanService.class);

    /**
     * It returns the list of topup plans which are Active
     *
     * @return - List<TopupPlan>
     */
    public List<TopupPlan> findAll() {
        List<TopupPlan> topupPlanList = topupPlanRepo.findByIsActive(true);
        return topupPlanList;
    }
}
