package com.alivecor.api.controller;

import com.alivecor.data.service.EcgHistoryService;
import com.alivecor.data.service.InterpretationService;
import com.alivecor.data.service.PatientConnectionService;
import com.alivecor.utils.EventType;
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

    /**
     * This api is used to handle the webhook event - ParticipantConnected,NewRecording,NewVendorSpecificInterpretation
     *
     * @param request
     * @throws IOException
     */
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


