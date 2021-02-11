package com.alivecore.service.data.service;

import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.model.PatientConnection;
import com.alivecore.service.data.db.repo.ConnectionPlanRepo;
import com.alivecore.service.data.db.repo.PatientConnectionRepo;
import com.alivecore.service.data.dto.PatientDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.Clock;
import java.util.List;

@Service
public class PatientConnectionService {
    Logger logger = LoggerFactory.getLogger(PatientConnectionService.class);

    @Autowired
    private PatientConnectionRepo patientConnectionRepo;

    @Autowired
    private ConnectionPlanRepo connectionPlanRepo;

    @Autowired
    private Clock clock;

    public List<PatientConnection> findAll() {
        return patientConnectionRepo.findAll();
    }

    public void savePatientConnection(String patientId) {

        //TODO Replace hard coded data with webclient call to Alivecor's get patient API
        PatientDto patientDto = new PatientDto(patientId, "MR01", "01-01-1998",
            "test@gmail.com", "Test", "Patient", 0);

        PatientConnection patientConnection = new PatientConnection();
        patientConnection.setPatientId(patientDto.getId());
        patientConnection.setStartDate(clock.millis());
        patientConnection.setEcgConsumed(0);
        ConnectionPlan connectionPlan = connectionPlanRepo.findByConnectionCode("C-01");
        if (connectionPlan != null) {
            patientConnection.setPlan(connectionPlan);
            patientConnection.setEcgLeft(connectionPlan.getMaxEcg());
        }
        patientConnection.setPlan(connectionPlan);
        patientConnection.setActive(Boolean.TRUE);

        patientConnectionRepo.save(patientConnection);
        logger.info("Saved " + patientId);

        /*String username="55c2c173-7bb3-4528-b8df-4b2ff778cdc4";
        String password="Alivecor123";
        String url="https://api-staging.kardia.com/v1/patients/wMIfYmvtglhS5pn6QOkCc8tnfc8ijepx";
        String[] command = {"curl", "-H", "Accept:application/json", "-u", username+":"+password , url};
        ProcessBuilder process = new ProcessBuilder(command);
        Process p;
        try
        {
            p = process.start();
            BufferedReader reader =  new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder builder = new StringBuilder();
            String line = null;
            while ( (line = reader.readLine()) != null) {
                builder.append(line);
                builder.append(System.getProperty("line.separator"));
            }
            String result = builder.toString();
            System.out.print(result);

        }
        catch (IOException e)
        {   System.out.print("error");
            e.printStackTrace();
        }*/
    }
}
