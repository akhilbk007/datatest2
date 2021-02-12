package com.alivecore.service.api.controller;

import com.alivecore.service.data.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/sms")
public class SmsApi {

    private static final Logger logger = LoggerFactory.getLogger(SmsApi.class);

    @Autowired
    private SmsService smsService;

    @GetMapping(value = "/")
    public void sendSms() throws IOException {

        logger.info("Before");
//        smsService.sendSMS();
        smsService.testMethod();
        logger.info("After");
    }
}
