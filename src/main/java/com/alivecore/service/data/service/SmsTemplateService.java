package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.SmsTemplate;
import com.alivecore.service.data.db.repo.SmsTemplateRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmsTemplateService {
    Logger logger = LoggerFactory.getLogger(SmsTemplateService.class);

    @Autowired
    private SmsTemplateRepo smsTemplateRepo;

    public List<SmsTemplate> findAll() {
        return smsTemplateRepo.findAll();
    }

}
