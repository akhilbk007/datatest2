package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientTopup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientTopupRepo extends JpaRepository<PatientTopup, String> {


    PatientTopup findByPatientConnectionId(Long patientConnectionId);
}
