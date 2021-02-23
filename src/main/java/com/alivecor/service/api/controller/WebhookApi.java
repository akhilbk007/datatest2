package com.alivecor.service.api.controller;

import com.alivecor.service.data.service.EcgHistoryService;
import com.alivecor.service.data.service.InterpretationService;
import com.alivecor.service.data.service.PatientConnectionService;
import com.alivecor.service.util.definition.EventType;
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
        
        switch (eventType) {
            case PARTICIPANT_CONNECTED:
                patientConnectionService.savePatientConnection(request);
                break;
            case PARTICIPANT_DISCONNECTED:
                logger.info("Participant Disconnected");
                break;
            case NEW_RECORDING:
                ecgHistoryService.saveEcgHistory(request);
                break;

            case NEW_VENDORSPECIFICINTERPRETATION:
                interpretationService.saveInterpretation(request);
                break;

            default:
                logger.info("Other Event");
                break;
        }
    }
}


