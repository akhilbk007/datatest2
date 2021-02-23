package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.AlertsConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertsConfigRepo extends JpaRepository<AlertsConfig, String> {
    @Override
    List<AlertsConfig> findAll();
}
