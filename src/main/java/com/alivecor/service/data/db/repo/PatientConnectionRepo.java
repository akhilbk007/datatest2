package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.PatientConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientConnectionRepo extends JpaRepository<PatientConnection, String> {

   Optional<PatientConnection>  findByPatientId(String patientId);


}
