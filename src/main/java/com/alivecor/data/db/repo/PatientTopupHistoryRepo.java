package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientTopupHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PatientTopupHistoryRepo extends JpaRepository<PatientTopupHistory, String> {


    PatientTopupHistory findByPatientConnectionId(Long patientConnectionId);

    @Query(value = "SELECT SUM(patientTopup.ecgTopup) " +
        "FROM PatientTopupHistory patientTopup " +
        "WHERE patientTopup.patientConnection = :patientConnection " +
        "GROUP BY patientTopup.patientConnection")
    Integer getTopupForConnection(PatientConnection patientConnection);
}
