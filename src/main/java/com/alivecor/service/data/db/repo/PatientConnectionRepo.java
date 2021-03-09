package com.alivecor.service.data.db.repo;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.data.dto.resource.PatientResource;
import com.alivecor.service.data.dto.resource.PatientResource;
import com.alivecor.service.util.definition.PlanStatus;
import com.alivecor.util.definition.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientConnectionRepo extends JpaRepository<PatientConnection, String> {

    @Override
    List<PatientConnection> findAll();

    List<PatientConnection> findByPatientId(String patientId);

    PatientConnection findByPatientProfileAndStatus(PatientProfile patientProfile, PlanStatus active);

    @Query(value = "SELECT NEW com.alivecor.service.data.dto.resource.PatientResource(patientConnection, patientTopup) " +
            "From PatientConnection patientConnection " +
            "INNER JOIN PatientProfile patientProfile ON patientConnection.patientProfile.id = patientProfile.id " +
            "INNER JOIN ConnectionPlan connectionPlan ON patientConnection.plan.id = connectionPlan.id " +
            "LEFT JOIN PatientTopup patientTopup ON patientConnection.id = patientTopup.patientConnection.id " +
            "WHERE patientConnection.status = 0 " +
            "AND patientProfile.mrn = :mrn")
    PatientResource fetchPatient(String mrn);


    PatientConnection findByPatientProfileAndConnectionStatus(PatientProfile patientProfile, boolean connectionstatus);

    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.status = 0 " +
            "AND patientConnection.patientProfile.id = :patientProfileId")
    PatientConnection findCurrentPlan(Long patientProfileId);

    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.patientProfile.id = :patientProfileId " +
            "GROUP BY patientConnection.patientProfile.id, patientConnection.id " +
            "ORDER BY patientConnection.startDate DESC")
    List<PatientConnection> findPatientConnections(Long patientProfileId);

    List<PatientConnection> findByStatus(PlanStatus planStatus);

    List<PatientConnection> findByEndDate(long endDate);

    List<PatientConnection> findByStartDate(long startDate);


    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.status = 2 " +
            "AND patientConnection.patientProfile.id = :patientProfileId " +
            "AND patientConnection.startDate BETWEEN :startDate AND :endDate")
    List<PatientConnection> findFuturePlan(Long patientProfileId, Long startDate, Long endDate);

}
