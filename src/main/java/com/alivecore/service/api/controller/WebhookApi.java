package com.alivecore.service.api.controller;

import com.alivecore.service.data.service.EcgHistoryService;
import com.alivecore.service.data.service.InterpretationService;
import com.alivecore.service.data.service.PatientConnectionService;
import com.alivecore.service.util.definition.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/webhook")
public class WebhookApi {

    private static final Logger logger = LoggerFactory.getLogger(WebhookApi.class);

    @Autowired
    private PatientConnectionService patientConnectionService;

    @Autowired
    private EcgHistoryService ecgHistoryService;

    @Autowired
    private InterpretationService interpretationService;

    @PostMapping("/")
    public void callWebhhook(@RequestBody Map<String, String> request) throws IOException {

        logger.info("Web hook called ....data : {}", request.toString());

        String eventTypeValue = request.get("eventType");
        EventType eventType = EventType.getEnumByValue(eventTypeValue);
        logger.info(request.toString());
        switch (eventType) {
            case PARTICIPANT_CONNECTED:
                patientConnectionService.savePatientConnection(request.get("patientId"));
                break;
            case PARTICIPANT_DISCONNECTED:
                logger.info("Participant Disconnected");
                break;
            case NEW_RECORDING:
                ecgHistoryService.saveEcgHistory(request.get("patientId"), request
                    .get("recordingId"));
                break;

            case NEW_VENDORSPECIFICINTERPRETATION:
                interpretationService.saveInterpretation(request.get("recordingId"),request.get("remarks"));
                break;

            default:
                logger.info("Other Event");
                break;
        }
    }
}


