package com.alivecore.service.data.db.repo;

import com.alivecore.service.data.db.model.PatientConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientConnectionRepo extends JpaRepository<PatientConnection, String> {
}
