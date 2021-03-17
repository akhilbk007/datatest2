package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientTopupHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.Optional;

public interface PatientTopupHistoryRepo extends JpaRepository<PatientTopupHistory, String> {


    PatientTopupHistory findByPatientConnectionId(Long patientConnectionId);

    Optional<PatientTopupHistory> findTopByExpiry(Date currentDate, Date endDate);
}
