package com.alivecore.service.api.controller;

import com.alivecore.service.data.service.PatientConnectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/webhook")
public class WebhookApi {

    private static final Logger logger = LoggerFactory.getLogger(WebhookApi.class);

    @Autowired
    PatientConnectionService patientConnectionService;

    @PostMapping("/")
    public String callWebhhook(@RequestBody Map<String, Object> request) {

        if (request.containsKey("customParticipantId")) {
            if (request.containsValue("participantConnected")) {
                patientConnectionService.savePatientConnection();
                return "Connected";
            } else if (request.containsValue("participantDisconnected")) {
                logger.info("Participant Disconnected");
                return "Disconnected";
            }
        } else if (request.containsKey("recordingId")) {
            logger.info("New Recording");
            return "New Recording";
        }
        return "Other";
    }
}
