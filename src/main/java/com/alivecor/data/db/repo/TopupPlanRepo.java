package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.PatientConnection;
import com.alivecor.data.db.model.TopupPlan;
import com.alivecor.utils.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopupPlanRepo extends JpaRepository<TopupPlan, String> {

   List<TopupPlan> findByIsActive(boolean isActive);
}
