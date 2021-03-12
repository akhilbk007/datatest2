package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.EcgHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcgHistoryRepo extends JpaRepository<EcgHistory, String> {

    @Override
    List<EcgHistory> findAll();
    // Optional<EcgHistory> findByPatientId(String patientId);
    //EcgHistory findByPatientId(String patientId);

    Optional<EcgHistory> findByRecordingId(String recordingId);


    @Query(nativeQuery=true, value = "Select ecgHistory " +
            "FROM EcgHistory ecgHistory " +
            "LEFT JOIN Interpretation interpretation ON ecgHistory.id = interpretation.history.id " +
            "INNER JOIN ConnectionPlan connectionPlan ON connectionPlan.id = ecgHistory.plan.id " +
            "INNER JOIN PatientConnection patientConnection ON connectionPlan.id = patientConnection.plan.id " +
            "INNER JOIN PatientProfile patientProfile ON patientConnection.patient.profile.id = patientProfile.id")
             List<EcgHistory> fetchEcgReport();


}