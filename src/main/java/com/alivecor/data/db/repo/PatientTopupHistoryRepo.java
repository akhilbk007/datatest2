package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientTopupHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.Optional;

public interface PatientTopupHistoryRepo extends JpaRepository<PatientTopupHistory, String> {


    PatientTopupHistory findByPatientConnectionId(Long patientConnectionId);

    @Query(value = "select * from patient_topup_history where " +
        "(expire_timestamp>=:startDate) and " +
        "(expire_timestamp<=:endDate) ", nativeQuery = true)
    Optional<PatientTopupHistory> findTopByExpiry(@Param("startDate") Date startDate,
                                                  @Param("endDate") Date endDate);
}
