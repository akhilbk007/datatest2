
package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientProfileRepo extends JpaRepository<PatientProfile, String> {

    PatientProfile findByMrn(String mrn);
}
