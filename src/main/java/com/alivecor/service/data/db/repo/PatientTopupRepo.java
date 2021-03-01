package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.PatientConnection;
import com.alivecor.service.data.db.model.PatientTopup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientTopupRepo extends JpaRepository<PatientTopup, String> {


    PatientTopup findByPatientConnectionId(Long patientConnectionId);
}
