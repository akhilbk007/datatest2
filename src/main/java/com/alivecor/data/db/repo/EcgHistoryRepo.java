package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.EcgHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface EcgHistoryRepo extends JpaRepository<EcgHistory, String> {

    @Override
    List<EcgHistory> findAll();
    // Optional<EcgHistory> findByPatientId(String patientId);
    //EcgHistory findByPatientId(String patientId);

    Optional<EcgHistory> findByRecordingId(String recordingId);


    @Query(value = "Select pf.first_name,pf.last_name,pf.mrn,pf.dob,pf.phone,cp.name,ecg_history.creation_date as ecg_date, " +
        "ecg_history.device_serial,ip.remarks,ip.creation_date from ecg_history " +
        "LEFT JOIN interpretation ip " +
        "ON ecg_history.id = ip.history_id " +
        "INNER JOIN patient_connection pc " +
        "ON pc.id = ecg_history.patient_connection_id " +
        "Inner Join connection_plan cp " +
        "On cp.id = pc.plan_id " +
        "Inner JOIN patient_profile pf " +
        "ON pc.patient_profile_id = pf.id " +
        "Where (ecg_history.creation_date Between :fromDate AND :toDate) " +
        "AND pf.practice_id = :practiceId", nativeQuery = true)
    List<Object[]> fetchEcgReport(@Param("fromDate") Date fromDate,
                                  @Param("toDate") Date toDate,
                                  @Param("practiceId") Long practiceId);

    @Query(value = "Select pf.first_name,pf.last_name,pf.mrn,pf.dob,pf.phone,cp.name,ecg_history.creation_date as ecg_date, " +
        "ecg_history.device_serial,ip.remarks,ip.creation_date from ecg_history " +
        "LEFT JOIN interpretation ip " +
        "ON ecg_history.id = ip.history_id " +
        "INNER JOIN patient_connection pc " +
        "ON pc.id = ecg_history.patient_connection_id " +
        "Inner Join connection_plan cp " +
        "On cp.id = pc.plan_id " +
        "Inner JOIN patient_profile pf " +
        "ON pc.patient_profile_id = pf.id " +
        "Where (ecg_history.creation_date Between :fromDate AND :toDate) " +
        "AND pf.mrn = :mrn " +
        "AND pf.practice_id = :practiceId", nativeQuery = true)
    List<Object[]> fetchEcgReportByMrn(@Param("fromDate") Date fromDate,
                                       @Param("toDate") Date toDate,
                                       @Param("mrn") String mrn,
                                       @Param("practiceId") Long practiceId);


}