package com.alivecore.service.data.db.repo;

import com.alivecore.service.data.db.dto.Ecg;
import com.alivecore.service.data.db.model.EcgHistory;
import com.alivecore.service.data.db.model.PatientConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcgHistoryRepo extends JpaRepository<EcgHistory, String> {

    @Override
    List<EcgHistory> findAll();
   // Optional<EcgHistory> findByPatientId(String patientId);
    //EcgHistory findByPatientId(String patientId);

    EcgHistory findByRecordingId(String recordingId);

}
