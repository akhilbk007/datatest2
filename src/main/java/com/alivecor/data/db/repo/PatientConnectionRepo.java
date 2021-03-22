package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.utils.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientConnectionRepo extends JpaRepository<PatientConnection, String> {

    @Override
    List<PatientConnection> findAll();

    List<PatientConnection> findByPatientId(String patientId);

    PatientConnection findByPatientProfileAndStatus(PatientProfile patientProfile, PlanStatus planStatus);

    List<PatientConnection> findByStatus(PlanStatus planStatus);

    List<PatientConnection> findByEndDateTimestamp(Date endDate);

    List<PatientConnection> findByStartDateTimestamp(Date startDate);


//    @Query(value = "SELECT NEW com.alivecor.data.dto.resource.PatientResource(patientConnection, patientTopup) " +
//        "From PatientConnection patientConnection " +
//        "INNER JOIN PatientProfile patientProfile ON patientConnection.patientProfile.id = patientProfile.id " +
//        "INNER JOIN ConnectionPlan connectionPlan ON patientConnection.plan.id = connectionPlan.id " +
//        "LEFT JOIN PatientTopupHistory patientTopup ON patientConnection.id = patientTopup.patientConnection.id " +
//        "WHERE patientConnection.status = :planStatus " +
//        "AND patientProfile.mrn = :mrn")
//    PatientResource fetchPatient(String mrn, PlanStatus planStatus);

    @Query("SELECT SUM(patientTopup.ecgTopup), patientConnection " +
        "FROM PatientTopupHistory patientTopup " +
        "RIGHT JOIN PatientConnection patientConnection ON patientTopup.patientConnection.id = patientConnection.id " +
        "WHERE patientConnection.patientProfile.mrn = :mrn " +
        "AND patientConnection.status = :planStatus" +
        "GROUP BY patientConnection.id")
    Object[] fetchPatient(String mrn, PlanStatus planStatus);


    PatientConnection findByPatientProfileAndConnectionStatus(PatientProfile patientProfile, boolean connectionstatus);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.status = :planStatus " +
        "AND patientConnection.patientProfile.id = :patientProfileId")
    PatientConnection findCurrentPlan(Long patientProfileId, PlanStatus planStatus);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.patientProfile.id = :patientProfileId " +
        "GROUP BY patientConnection.patientProfile.id, patientConnection.id " +
        "ORDER BY patientConnection.startDate DESC")
    List<PatientConnection> findPatientConnections(Long patientProfileId);

    @Query(value = "SELECT patConnection.patientId " +
        "FROM PatientConnection patConnection " +
        "WHERE patConnection.startDateTimestamp >= :nextDate")
    List<String> findPatientsWithQueuedPlans(Date nextDate);

    @Query(value = "SELECT patConnection " +
        "FROM PatientConnection patConnection " +
        "WHERE(patConnection.endDateTimestamp >= :fromDate AND patConnection.endDateTimestamp < :toDate) " +
        "AND patConnection.status = :planStatus " +
        "AND (:size = 0 OR patConnection.patientId NOT IN :patientIds)")
    List<PatientConnection> findPatientsToSendAlerts(Date fromDate, Date toDate, List<String> patientIds, Integer size, PlanStatus planStatus);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.status = :planStatus " +
        "AND patientConnection.patientProfile.id = :patientProfileId " +
        "AND patientConnection.startDateTimestamp BETWEEN :startDate AND :endDate")
    List<PatientConnection> findFuturePlan(Long patientProfileId, Date startDate, Date endDate, PlanStatus planStatus);

    Optional<PatientConnection> findByPatientIdAndStatus(String patientId, PlanStatus planStatus);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.patientProfile.mrn = :mrn " +
        "AND patientConnection.connectionStatus = true " +
        "AND patientConnection.endDateTimestamp = (SELECT max(patConnection.endDateTimestamp) " +
        "FROM PatientConnection patConnection " +
        "WHERE patConnection.patientProfile.mrn = :mrn)")
    Optional<PatientConnection> findLatestPatientConnection(String mrn);
}

