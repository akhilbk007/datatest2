package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.EmailTemplate;
import com.alivecore.service.data.db.repo.EmailTemplateRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailTemplateService {

    Logger logger = LoggerFactory.getLogger(EmailTemplateService.class);

    @Autowired
    private EmailTemplateRepo emailTemplateRepo;

    public List<EmailTemplate> findAll() {
        return emailTemplateRepo.findAll();
    }

}
