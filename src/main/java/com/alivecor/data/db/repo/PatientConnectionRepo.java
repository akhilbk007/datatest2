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

    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.endDateTimestamp >= :endDate " +
            "AND patientConnection.endDateTimestamp < :currentDate")
    List<PatientConnection> findByEndDateTimestamp(Date endDate,Date currentDate);


    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.startDateTimestamp >= :startDate " +
            "AND patientConnection.startDateTimestamp < :nextDate")
    List<PatientConnection> findByStartDateTimestamp(Date startDate,Date nextDate);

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
    List<PatientConnection> findOverlappingFuturePlans(Long patientProfileId, Date startDate, Date endDate, PlanStatus planStatus);

    Optional<PatientConnection> findByPatientIdAndStatus(String patientId, PlanStatus planStatus);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.patientProfile.mrn = :mrn " +
        "AND patientConnection.connectionStatus = true " +
        "AND patientConnection.endDateTimestamp = (SELECT max(patConnection.endDateTimestamp) " +
        "FROM PatientConnection patConnection " +
        "WHERE patConnection.patientProfile.mrn = :mrn)")
    Optional<PatientConnection> findLatestPatientConnection(String mrn);

    @Query(value = "SELECT patientConnection " +
        "FROM PatientConnection patientConnection " +
        "WHERE patientConnection.patientProfile = :patientProfile " +
        "AND patientConnection.status = :planStatus")
    List<PatientConnection> findByProfileAndStatus(PatientProfile patientProfile, PlanStatus planStatus);


   /* @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.status = :planStatus " +
            "AND patientConnection.endDateTimestamp BETWEEN :fromDate AND :toDate "+
            "AND (:mrn is null OR patientConnection.patientProfile.mrn = :mrn)")
    List<PatientConnection> findActivePlans(Date fromDate, Date toDate, PlanStatus planStatus,String mrn);
*/

    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.status = :planStatus " +
//            "AND patientConnection.endDateTimestamp BETWEEN :fromDate AND :toDate "+
            "AND (:mrn is null OR patientConnection.patientProfile.mrn = :mrn)")
    List<PatientConnection> findActivePlans(PlanStatus planStatus,String mrn);

    @Query(value = "SELECT patientConnection " +
            "FROM PatientConnection patientConnection " +
            "WHERE patientConnection.endDateTimestamp >= :fromDate " +
            "AND patientConnection.endDateTimestamp <=:currentDate " +
            "AND (:mrn is null OR patientConnection.patientProfile.mrn = :mrn)")
    List<PatientConnection> findPlansByEndDate(Date fromDate,Date currentDate, String mrn);

}

