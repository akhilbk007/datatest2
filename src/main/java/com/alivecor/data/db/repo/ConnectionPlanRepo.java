package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.ConnectionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConnectionPlanRepo extends JpaRepository<ConnectionPlan, String> {
    @Override
    List<ConnectionPlan> findAll();

    List<ConnectionPlan> findByconnectionCode(String code);

    ConnectionPlan findByConnectionCode(String code);

    List<ConnectionPlan> findByIsActive(boolean isActive);
}
