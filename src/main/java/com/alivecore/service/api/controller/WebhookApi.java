package com.alivecore.service.api.controller;


import com.alivecore.service.api.entity.Patient;
import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.service.EcgHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;


@RestController
@RequestMapping("/webhook")
public class WebhookApi {

    private static final Logger logger = LoggerFactory.getLogger(WebhookApi.class);


    @Autowired
    private WebClient.Builder webClientBuilder;

    @Autowired
    private EcgHistoryService ecgHistoryService;

    @PostMapping(value = "/")
    public String callWebhhook(@RequestBody Map<String, Object> request) {

        if (request.containsKey("customParticipantId")) {
            if (request.containsValue("participantConnected")) {
                logger.info("Participant Connected");
                return "Connected";
            } else if (request.containsValue("participantDisconnected")) {
                logger.info("Participant Disconnected");
                return "Disconnected";
            }
        } else if (request.containsKey("recordingId")) {
            logger.info("New Recording");
            String patientId = (String) request.get("patientId");
        EcgHistory ecgHistory = ecgHistoryService.findNewRecording(patientId);
            logger.info(ecgHistory.toString());
        }
        return "Other";
    }
}
/*


        Response response = doGetRequest("https://localhost:9009/webhook/api-event");
        String eventType = response.jsonPath().getString("eventType");
        if (eventType.equals(EventType.participantConnected)) {
            String patientId = response.jsonPath().getString("patientId");
            webClientBuilder.build()
                    .get()
                    .uri("https://api.kardia.com/v1/patients/" + patientId)
                    .retrieve()
                    .bodyToMono()
                    .block();


        }
        if (eventType.equals(EventType.participantDisconnected)) {

        }

        if (eventType.equals(EventType.newRecording)) {
            String patientId = response.jsonPath().getString("patientId");
            EcgHistory ecgHistory = webClientBuilder.build()
                    .get()
                    .uri("https://api.kardia.com/v1/recordings/" + Id)
                    .retrieve()
                    .bodyToMono(EcgHistory.class)
                    .block();
        }
    }

    public static Response doGetRequest(String endpoint) {
        RestAssured.defaultParser = Parser.JSON;

        return
                given().headers("Content-Type", ContentType.JSON, "Accept", ContentType.JSON).
                        when().get(endpoint).
                        then().contentType(ContentType.JSON).extract().response();
    }
*/



