package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientProfileRepo extends JpaRepository<PatientProfile, String> {

    @Query(value = "SELECT pp " +
        "from PatientProfile pp " +
        "where LOWER(pp.mrn) = LOWER(:mrn)")
    PatientProfile findByMrn(String mrn);

    Optional<PatientProfile> findByPatientId(String patientId);
}
