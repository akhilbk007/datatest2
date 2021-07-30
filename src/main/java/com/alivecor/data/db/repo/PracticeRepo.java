package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.Practice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PracticeRepo extends JpaRepository<Practice, Long> {

    @Query(value = "SELECT p " +
        "FROM Practice p " +
        "WHERE LOWER(p.mrnPrefix) = LOWER(:mrnPrefix)")
    Practice findByMrnPrefix(String mrnPrefix);

    Practice findByTeamId(String teamId);
}
