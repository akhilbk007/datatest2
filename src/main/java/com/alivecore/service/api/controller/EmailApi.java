package com.alivecore.service.api.controller;

import com.alivecore.service.data.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailApi {

    @Autowired
    private EmailService emailService;

    private static final Logger logger = LoggerFactory.getLogger(EmailApi.class);

    @GetMapping(value = "/send")
    @CrossOrigin
    public void sendSms() {
//        emailService.sendEmail();


    }

}
