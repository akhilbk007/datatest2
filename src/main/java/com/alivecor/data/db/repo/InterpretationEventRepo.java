package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.InterpretationEvent;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.stereotype.Repository;

@Repository
public interface InterpretationEventRepo extends JpaRepositoryImplementation<InterpretationEvent, Long> {
}
