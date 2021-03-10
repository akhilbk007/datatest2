package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientTopupHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientTopupHistoryRepo extends JpaRepository<PatientTopupHistory, String> {


    PatientTopupHistory findByPatientConnectionId(Long patientConnectionId);
}
