package com.alivecore.service.data.db.repo;

import com.alivecore.service.data.db.model.ConnectionPlan;
import com.alivecore.service.data.db.model.Interpretation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterpretationRepo extends JpaRepository<Interpretation, String> {

    @Override
    List<Interpretation> findAll();
}
