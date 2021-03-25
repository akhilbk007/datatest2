package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientConnection;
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

    @Query(value = "select * from patient_topup_history where " +
        "(patient_connection_id =:patientConnId) and " +
        "(id !=:topupId) and " +
        "(expire_timestamp <=:endDate) ", nativeQuery = true)
    Optional<PatientTopupHistory> findByPrevTopup(@Param("patientConnId") Long patientConnId,
                                                  @Param("topupId") Long topupId,
                                                  @Param("endDate") Date endDate);

    @Query(value = "SELECT SUM(patientTopup.ecgTopup) " +
        "FROM PatientTopupHistory patientTopup " +
        "WHERE patientTopup.patientConnection = :patientConnection " +
        "GROUP BY patientTopup.patientConnection")
    Integer getTopupForConnection(PatientConnection patientConnection);
}
