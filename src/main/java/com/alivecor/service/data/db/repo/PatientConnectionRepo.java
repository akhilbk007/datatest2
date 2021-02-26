package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.PatientConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientConnectionRepo extends JpaRepository<PatientConnection, String> {

    @Override
    List<PatientConnection> findAll();

    List<PatientConnection> findByPatientId(String patientId);

//    PatientConnection findByPatientProfileIdandStatus(String patientProfileId);


}
