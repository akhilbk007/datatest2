package com.alivecore.service.data.service;

import com.alivecore.service.api.entity.Patient;
import com.alivecore.service.data.db.dto.Ecg;
import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.repo.EcgHistoryRepo;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class EcgHistoryService {
    Logger logger = LoggerFactory.getLogger(EcgHistoryService.class);

    @Autowired
    private EcgHistoryRepo ecgHistoryRepo;

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private WebClient.Builder webClientBuilder;

    public List<EcgHistory> findAll() {
        return ecgHistoryRepo.findAll();
    }


    public EcgHistory findNewRecording(String patientId) {

       Optional<PatientConnection> OptionalPatientConnection = patientConnectionRepo.findByPatientId(patientId);
        if(OptionalPatientConnection.isPresent())
        {
            PatientConnection patientConnection =   OptionalPatientConnection.get();
            patientConnection.setEcgConsumed(1);
            patientConnectionRepo.save(patientConnection);
        }
        else
        {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "PatientId not found");
        }

       Ecg ecg = null;
        String id = "dfds43445";
        ecg.setId(id);
        ecg.setPatientId(patientId);
        ecg.setDuration(3000);
        ecg.setHeartRate(60);
        ecg.setNote("Drank coffee, having palpitations");
        ecg.setAlgorithmDetermination("normal");
        ecg.setData("raw");
        ecg.setRecordedAt("2008-09-15T15:53:00+05:00");


         /*   Ecg ecg = webClientBuilder.build()
                .get()
                .uri("https://api-staging.kardia.com/v1/recordings/" + ecg.getId())
                .retrieve()
                .bodyToMono(Ecg.class)
                .block();
                return new EcgHistory(ecg.getId(),ecg.getPatientID(),ecg.getRecordedAt(),"dev6123")
*/

       EcgHistory ecg_History = new EcgHistory();
        ecg_History.setDeviceSerial("Device612");
        ecg_History.setTimestamp(20200502);
        ecg_History.setPatientId(ecg.getPatientId());

        ecgHistoryRepo.save(ecg_History);
        return ecg_History;


    }
}